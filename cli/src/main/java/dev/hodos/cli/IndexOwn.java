package dev.hodos.cli;

import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * Indexes a tree, then again with {@code --rebuild} into a second folder, and fails when the two
 * folders differ: a kept page and a compiled one must give the same bytes.
 */
final class IndexOwn {

  private IndexOwn() {}

  public static void main(String[] args) throws IOException {
    System.exit(run(args, System.err));
  }

  static int run(String[] args, PrintStream err) throws IOException {
    int first = Hodos.commandLine().execute(args);
    if (first != 0) {
      return first;
    }
    Path root = Path.of(args[args.length - 1]);
    Path second = Files.createTempDirectory("hodos-index-own");
    try {
      List<String> rebuilt = new ArrayList<>(Arrays.asList(args));
      rebuilt.add(rebuilt.size() - 1, "--rebuild");
      rebuilt.add(rebuilt.size() - 1, "--into");
      rebuilt.add(rebuilt.size() - 1, second.toString());
      int again = Hodos.commandLine().execute(rebuilt.toArray(String[]::new));
      if (again != 0) {
        return again;
      }
      List<String> differing = differing(root.resolve(".hodos/index"), second);
      differing.forEach(name -> err.println("index differs from its rebuild: " + name));
      return differing.isEmpty() ? 0 : 1;
    } finally {
      delete(second);
    }
  }

  private static List<String> differing(Path kept, Path rebuilt) throws IOException {
    List<String> names = new ArrayList<>(names(kept));
    names(rebuilt).stream().filter(name -> !names.contains(name)).forEach(names::add);
    List<String> differing = new ArrayList<>();
    for (String name : names) {
      Path one = kept.resolve(name);
      Path other = rebuilt.resolve(name);
      if (!Files.isRegularFile(one)
          || !Files.isRegularFile(other)
          || Files.mismatch(one, other) != -1) {
        differing.add(name);
      }
    }
    return differing;
  }

  private static List<String> names(Path folder) throws IOException {
    try (Stream<Path> files = Files.walk(folder)) {
      return files
          .filter(Files::isRegularFile)
          .map(file -> folder.relativize(file).toString())
          .sorted()
          .toList();
    }
  }

  private static void delete(Path folder) {
    try (Stream<Path> files = Files.walk(folder)) {
      for (Path each : files.sorted(Comparator.reverseOrder()).toList()) {
        Files.delete(each);
      }
    } catch (IOException e) {
      throw new UncheckedIOException("cannot delete " + folder, e);
    }
  }
}
