package dev.hodos.adapter.process;

import dev.hodos.adapter.diff.UnifiedDiff;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.port.TestRun;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public final class CommandTestRun implements TestRun {

  private final Path root;
  private final List<String> command;
  private final Duration limit;

  public CommandTestRun(Path root, List<String> command, Duration limit) {
    if (command.isEmpty()) {
      throw new ConfigurationException(
          "hodos.yml names no `proof.command`, the command that runs the tests");
    }
    this.root = root;
    this.command = List.copyOf(command);
    this.limit = limit;
  }

  @Override
  public List<String> paths(String diff) {
    return new UnifiedDiff(diff).paths();
  }

  @Override
  public Report run(String diff) {
    Path copy;
    try {
      copy = Files.createTempDirectory("hodos-proof");
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot create a temporary copy of " + root, e);
    }
    try {
      copy(copy);
      if (!diff.isEmpty() && !new UnifiedDiff(diff).applyTo(copy)) {
        return new Report(Ending.NOT_APPLIED, List.of());
      }
      return started(copy);
    } finally {
      delete(copy);
    }
  }

  private Report started(Path copy) {
    Program.Run run =
        Program.command(command, limit)
            .run(copy, List.of(), new Program.Options("", Map.of(), false))
            .orElseThrow();
    if (run.stopped()) {
      return new Report(Ending.TIMED_OUT, List.of());
    }
    List<Path> reports = files(copy).filter(JunitReports::isReport).toList();
    return run.exit() != 0 && reports.isEmpty()
        ? new Report(Ending.NOT_COMPILED, List.of())
        : new Report(Ending.RAN, new JunitReports().read(reports));
  }

  private void copy(Path copy) {
    try {
      Files.walkFileTree(
          root,
          new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attributes)
                throws IOException {
              if (dir.equals(root.resolve(".git"))) {
                return FileVisitResult.SKIP_SUBTREE;
              }
              Files.createDirectories(copy.resolve(root.relativize(dir).toString()));
              return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes)
                throws IOException {
              if (!JunitReports.isReport(file)) {
                Files.copy(file, copy.resolve(root.relativize(file).toString()));
              }
              return FileVisitResult.CONTINUE;
            }
          });
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot copy " + root, e);
    }
  }

  private static Stream<Path> files(Path directory) {
    try (Stream<Path> walked = Files.walk(directory)) {
      return walked.filter(Files::isRegularFile).sorted().toList().stream();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + directory, e);
    }
  }

  private static void delete(Path directory) {
    try (Stream<Path> walked = Files.walk(directory)) {
      for (Path each : walked.sorted(Comparator.reverseOrder()).toList()) {
        Files.delete(each);
      }
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot remove " + directory, e);
    }
  }
}
