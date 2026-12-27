package dev.hodos.harness.gate;

import dev.hodos.harness.verb.Context;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

// A build stream names a decision record `NNNN-<slug>.md`; at the merge it takes the next free
// number, and every line holding `NNNN-<slug>` in a tracked file takes it too.
final class DecisionNumbers {

  private static final String FOLDER = "docs/decisions";
  private static final String PENDING = "NNNN";
  private static final Pattern NUMBERED = Pattern.compile("^(\\d{4})-.+\\.md$");

  private final Context context;

  DecisionNumbers(Context context) {
    this.context = context;
  }

  // The staged paths, empty when no record waits for a number.
  List<String> apply() {
    Path folder = context.repository().resolve(FOLDER);
    if (!Files.isDirectory(folder)) {
      return List.of();
    }
    List<String> names = names(folder);
    List<String> pending =
        names.stream().filter(each -> each.startsWith(PENDING + "-")).sorted().toList();
    int next =
        names.stream()
                .map(NUMBERED::matcher)
                .filter(Matcher::matches)
                .mapToInt(each -> Integer.parseInt(each.group(1)))
                .max()
                .orElse(0)
            + 1;
    List<String> staged = new ArrayList<>();
    for (String name : pending) {
      String number = "%04d".formatted(next);
      next++;
      String slug = name.substring(PENDING.length() + 1, name.length() - ".md".length());
      run("mv", FOLDER + "/" + name, FOLDER + "/" + number + "-" + slug + ".md");
      staged.add(FOLDER + "/" + name);
      staged.add(FOLDER + "/" + number + "-" + slug + ".md");
      staged.addAll(relink(PENDING + "-" + slug, number));
    }
    return staged;
  }

  private void run(String... arguments) {
    context.ports().repo().git(context.repository(), List.of(arguments));
  }

  private String out(String... arguments) {
    return context.ports().repo().git(context.repository(), List.of(arguments)).output().strip();
  }

  private List<String> relink(String pending, String number) {
    List<String> changed = new ArrayList<>();
    for (String tracked : out("ls-files").lines().toList()) {
      Path file = context.repository().resolve(tracked);
      String text = read(file);
      if (text.contains(pending)) {
        write(file, rewritten(text, pending, number));
        run("add", "--", tracked);
        changed.add(tracked);
      }
    }
    return changed;
  }

  private static String rewritten(String text, String pending, String number) {
    return text.lines()
            .map(line -> line.contains(pending) ? renumbered(line, pending, number) : line)
            .reduce((left, right) -> left + "\n" + right)
            .orElse("")
        + (text.endsWith("\n") ? "\n" : "");
  }

  private static String renumbered(String line, String pending, String number) {
    String linked = line.replace(pending, number + pending.substring(PENDING.length()));
    return line.contains("](" + pending + ".md)")
        ? linked.replaceAll(PENDING + "(?!-)", number)
        : linked;
  }

  private static List<String> names(Path folder) {
    try (Stream<Path> children = Files.list(folder)) {
      return children.map(each -> each.getFileName().toString()).toList();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot list " + folder, e);
    }
  }

  private static String read(Path file) {
    try {
      return Files.isRegularFile(file) ? Files.readString(file, StandardCharsets.UTF_8) : "";
    } catch (CharacterCodingException _) {
      return "";
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  private static void write(Path file, String text) {
    try {
      Files.writeString(file, text, StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + file, e);
    }
  }
}
