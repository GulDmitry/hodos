package dev.hodos.harness.board;

import dev.hodos.harness.verb.Context;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

// The backlog CLI numbers a new task past the files present, so a deleted task's id came back:
// the highest id git ever saw stays as one emptied stub, unless a task that stays holds it: a stub
// beside it would be a second file with one id.
public final class IdFloor {

  private static final String STUBS = "backlog/archive/tasks";

  private final Context context;

  public IdFloor(Context context) {
    this.context = context;
  }

  public Optional<Path> stub(List<String> closing) {
    String prefix = context.config().taskPrefix().toLowerCase(Locale.ROOT);
    Pattern id = Pattern.compile("(?i)(?:^|/)" + Pattern.quote(prefix) + "-(\\d+)");
    String seen =
        context
                .ports()
                .repo()
                .git(
                    context.repository(),
                    List.of("log", "--all", "--name-only", "--format=", "--", "backlog"))
                .output()
            + "\n"
            + String.join(
                "\n",
                Stream.of("backlog/tasks", "backlog/drafts", STUBS).flatMap(this::names).toList());
    Optional<Long> top =
        seen.lines()
            .map(id::matcher)
            .filter(Matcher::find)
            .map(found -> Long.parseLong(found.group(1)))
            .max(Long::compare);
    if (top.isEmpty()) {
      return Optional.empty();
    }
    List<String> leaving =
        closing.stream().map(file -> Path.of(file).getFileName().toString()).toList();
    boolean held =
        Stream.of("backlog/tasks", "backlog/drafts")
            .flatMap(this::names)
            .filter(name -> !leaving.contains(name))
            .map(id::matcher)
            .filter(Matcher::find)
            .anyMatch(found -> Long.parseLong(found.group(1)) == top.get());
    Path folder = context.repository().resolve(STUBS);
    Path stub = folder.resolve(prefix + "-" + top.get() + " - closed.md");
    if (!held && Files.exists(stub)) {
      return Optional.empty();
    }
    try {
      Files.createDirectories(folder);
      for (String old : names(STUBS).filter(name -> name.endsWith(" - closed.md")).toList()) {
        Files.delete(folder.resolve(old));
      }
      if (held) {
        return Optional.empty();
      }
      Files.writeString(
          stub,
          "---\nid: "
              + context.config().taskPrefix()
              + "-"
              + top.get()
              + "\ntitle: closed\nstatus: Done\n---\n",
          StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + stub, e);
    }
    return Optional.of(stub);
  }

  private Stream<String> names(String folder) {
    Path path = context.repository().resolve(folder);
    if (!Files.isDirectory(path)) {
      return Stream.empty();
    }
    try (Stream<Path> files = Files.list(path)) {
      return files.map(file -> file.getFileName().toString()).toList().stream();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot list " + path, e);
    }
  }
}
