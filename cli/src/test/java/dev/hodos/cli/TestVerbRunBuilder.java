package dev.hodos.cli;

import dev.hodos.adapter.cache.CacheFolder;
import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.profile.Profiles;
import dev.hodos.check.SizeGate;
import dev.hodos.cli.compose.CacheAssembly;
import dev.hodos.core.config.Budgets;
import dev.hodos.core.index.Verb;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Supplier;
import java.util.stream.Stream;
import jdk.jfr.Recording;
import jdk.jfr.consumer.RecordedEvent;
import jdk.jfr.consumer.RecordingFile;

/** Runs one verb, or one page gate, over a tree and counts the file reads and bytes it costs. */
final class TestVerbRunBuilder {

  static final int PAGE_TOKENS = 100;

  /** The arguments each verb is asked with; {@code <first>} stands for a requirement id. */
  private static List<String> given(Verb verb) {
    return switch (verb) {
      case INDEX -> List.of();
      case ROUTE -> List.of("gate link");
      case SEARCH -> List.of("gate", "");
      case OPEN -> List.of("<first>");
      case NEIGHBOURS -> List.of("<first>", "");
    };
  }

  private TestVerbRunBuilder() {}

  /** One call after a warm one, over an index the first call wrote and stamped. */
  static Run verb(Path tree, Verb verb) {
    List<String> given = given(verb);
    try {
      Indexing indexing =
          new Indexing(
              Objects.requireNonNull(Hodos.commandLine().getSubcommands().get("index"))
                  .getCommandSpec());
      CacheAssembly cache = new CacheAssembly(new CacheFolder(tree.resolve(".hodos")), "any-size");
      try (Stream<Path> files = Files.walk(tree)) {
        for (Path file : files.filter(Files::isRegularFile).toList()) {
          Files.setLastModifiedTime(
              file, FileTime.fromMillis(System.currentTimeMillis() - 3_600_000));
        }
      }
      Indexing.Indexed warm = indexing.index(tree, false, cache);
      List<String> asked =
          given.stream()
              .map(each ->
                  "<first>".equals(each) ? warm.reads().requirements("", 1).getFirst().id() : each)
              .toList();
      warm.verbs().answer(verb, asked, Optional.empty());
      return measured(
          tree,
          () ->
              indexing
                  .index(tree, false, cache)
                  .verbs()
                  .answer(verb, asked, Optional.empty(), Optional.of(PAGE_TOKENS))
                  .text());
    } catch (IOException e) {
      throw new UncheckedIOException("cannot measure " + verb + " over " + tree, e);
    }
  }

  /** A page gate over the tree: the pages it opened and the bytes it allocated. */
  static Run pageGate(Path tree) {
    DirectoryTree directory = new DirectoryTree(tree, new Profiles().reader("openspec", tree));
    return measured(
        tree,
        () -> String.valueOf(new SizeGate(new Budgets(200, 40, 8)).run(directory).findings()));
  }

  private static Run measured(Path tree, Supplier<String> work) {
    com.sun.management.ThreadMXBean threads =
        (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
    try (Recording recording = new Recording()) {
      recording.enable("jdk.FileRead").withThreshold(Duration.ZERO).withoutStackTrace();
      recording.start();
      long before = threads.getCurrentThreadAllocatedBytes();
      final String answer = work.get();
      final long allocated = threads.getCurrentThreadAllocatedBytes() - before;
      recording.stop();
      Path dump = tree.resolve("any-size.jfr");
      recording.dump(dump);
      List<RecordedEvent> events =
          RecordingFile.readAllEvents(dump).stream()
              .filter(event -> "jdk.FileRead".equals(event.getEventType().getName()))
              .toList();
      Files.delete(dump);
      return counted(answer, allocated, tree, events);
    } catch (IOException e) {
      throw new UncheckedIOException("cannot measure the run over " + tree, e);
    }
  }

  private static Run counted(String answer, long allocated, Path tree, List<RecordedEvent> events) {
    String root = tree.toAbsolutePath().normalize().toString();
    String index = root + "/.hodos/index/";
    List<String> indexed =
        events.stream()
            .map(event -> event.getString("path"))
            .filter(Objects::nonNull)
            .filter(path -> path.startsWith(index))
            .toList();
    Set<String> sources = new TreeSet<>();
    events.stream()
        .map(event -> event.getString("path"))
        .filter(Objects::nonNull)
        .filter(path -> path.startsWith(root) && path.endsWith(".md"))
        .forEach(sources::add);
    long lookups = indexed.stream().filter(path -> path.endsWith(".tbl")).count();
    return new Run(answer, indexed.size(), lookups, sources, allocated);
  }

  record Run(
      String answer, long indexReads, long lookups, Set<String> sourcesOpened, long allocated) {}
}
