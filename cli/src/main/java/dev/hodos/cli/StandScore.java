package dev.hodos.cli;

import dev.hodos.cli.compose.Gates;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// The score of the stand with no model: found and clean per gate and class, then the ranked
// retrieval, ablation and
// precision tables of the commands that print them. Run by `./gradlew standScore`.
final class StandScore {

  private static final String HEADER = "gate\tclass\tplanted\tfound\textra\n";

  private StandScore() {}

  // Arguments: the repository root, the stand folder, the output folder, then `name=tree` corpora.
  public static void main(String[] args) throws IOException {
    Path root = Path.of(args[0]);
    Path out = root.resolve(args[2]);
    Files.createDirectories(out);
    Files.writeString(
        out.resolve("gates.tsv"), gates(root.resolve("cli/src/test/resources/.stand"), Set.of()));
    Map<String, Path> trees = new TreeMap<>();
    for (int i = 3; i < args.length; i++) {
      trees.put(
          args[i].substring(0, args[i].indexOf('=')),
          root.resolve(args[i].substring(args[i].indexOf('=') + 1)));
    }
    Path stand = root.resolve(args[1]);
    Files.writeString(
        out.resolve("retrieval.tsv"),
        commands(
            trees,
            stand,
            "ceiling",
            List.of("--arms", "flat,search,neighbours", "--format", "tsv")));
    Files.writeString(
        out.resolve("ablations.tsv"),
        commands(
            trees,
            stand,
            "ablate",
            List.of(
                "--ranked",
                "--format",
                "tsv",
                "--thresholds",
                stand.resolve("thresholds").toString())));
    Files.writeString(out.resolve("precision.tsv"), precision(trees, stand));
  }

  static String gates(Path stands, Collection<String> only) throws IOException {
    Map<String, List<String>> classes = classes(stands, only);
    classes.forEach(StandScore::requireBoth);
    StringBuilder table = new StringBuilder(HEADER);
    for (Map.Entry<String, List<String>> gate : classes.entrySet()) {
      for (String plant : gate.getValue()) {
        table.append(row(gate.getKey(), plant, stands.resolve(gate.getKey()).resolve(plant)));
      }
    }
    return table.toString();
  }

  private static Map<String, List<String>> classes(Path stands, Collection<String> only)
      throws IOException {
    Map<String, List<String>> classes = new TreeMap<>();
    try (Stream<Path> gates = Files.list(stands)) {
      for (Path gate : gates.sorted().toList()) {
        String name = gate.getFileName().toString();
        if (Gates.descriptions().containsKey(name) && (only.isEmpty() || only.contains(name))) {
          try (Stream<Path> plants = Files.list(gate)) {
            classes.put(
                name,
                plants
                    .filter(plant -> Files.isRegularFile(plant.resolve("expected.txt")))
                    .map(plant -> plant.getFileName().toString())
                    .sorted()
                    .toList());
          }
        }
      }
    }
    return classes;
  }

  private static void requireBoth(String gate, List<String> plants) {
    if (!plants.contains("clean") || plants.size() < 2) {
      throw new IllegalStateException(
          "gate `" + gate + "` holds " + plants + ": it needs a `clean` tree and a planted one");
    }
  }

  private static String row(String gate, String plant, Path planted) throws IOException {
    List<String> expected =
        Files.readAllLines(planted.resolve("expected.txt")).stream()
            .filter(l -> !l.isBlank())
            .toList();
    Path copy = Files.createTempDirectory("stand-score");
    try {
      copy(planted, copy);
      Files.createDirectories(copy.resolve(".git"));
      Files.writeString(copy.resolve(".gitignore"), "*.local.txt\n");
      Set<String> printed =
          run(List.of("check", gate, copy.toString()), expected.isEmpty() ? 2 : 1)
              .lines()
              .filter(l -> !l.isBlank())
              .collect(Collectors.toSet());
      long found = expected.stream().filter(printed::contains).count();
      long extra = printed.stream().filter(line -> !expected.contains(line)).count();
      return gate + "\t" + plant + "\t" + expected.size() + "\t" + found + "\t" + extra + "\n";
    } finally {
      delete(copy);
    }
  }

  private static String commands(
      Map<String, Path> trees, Path stand, String verb, List<String> flags) {
    StringBuilder table = new StringBuilder();
    for (Map.Entry<String, Path> tree : trees.entrySet()) {
      Path cases = stand.resolve("cases").resolve(tree.getKey());
      if (Files.isDirectory(cases)) {
        List<String> args =
            new ArrayList<>(
                List.of("nav", verb, cases.toString(), "--tree", tree.getValue().toString()));
        args.addAll(flags);
        String printed = run(args);
        table.append(
            table.length() == 0
                ? printed
                : printed.lines().skip(1).collect(Collectors.joining("\n", "", "\n")));
      }
    }
    return table.toString();
  }

  private static String precision(Map<String, Path> trees, Path stand) {
    Path labels = stand.resolve("labels/hidden-comment.tsv");
    StringBuilder table = new StringBuilder("corpus\tprecision\n");
    if (Files.isRegularFile(labels)) {
      trees.forEach((name, tree) ->
          run(List.of("check", "--labels", labels.toString(), tree.toString()))
              .lines()
              .filter(line -> line.startsWith("precision:"))
              .forEach(line -> table.append(name).append('\t').append(line).append('\n')));
    }
    return table.toString();
  }

  private static String run(List<String> args) {
    return run(args, 1);
  }

  // A tree planted with an unreadable input expects no finding: the gate refuses it with exit 2.
  private static String run(List<String> args, int refusing) {
    StringWriter out = new StringWriter();
    int exit =
        Hodos.commandLine().setOut(new PrintWriter(out)).execute(args.toArray(String[]::new));
    if (exit > refusing || (exit == 1 && !args.contains("check"))) {
      throw new IllegalStateException("`hodos " + String.join(" ", args) + "` exited " + exit);
    }
    return out.toString();
  }

  private static void copy(Path from, Path to) throws IOException {
    try (Stream<Path> walk = Files.walk(from)) {
      for (Path file : walk.toList()) {
        Path target = to.resolve(from.relativize(file).toString());
        if (Files.isDirectory(file)) {
          Files.createDirectories(target);
        } else if (!"expected.txt".equals(file.getFileName().toString())) {
          Files.copy(file, target);
        }
      }
    }
  }

  private static void delete(Path folder) {
    try (Stream<Path> walk = Files.walk(folder)) {
      for (Path file : walk.sorted(java.util.Comparator.reverseOrder()).toList()) {
        Files.delete(file);
      }
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot delete " + folder, e);
    }
  }
}
