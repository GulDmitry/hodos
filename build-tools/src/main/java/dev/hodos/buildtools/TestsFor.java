package dev.hodos.buildtools;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class TestsFor {

  private static final String MAIN = "/src/main/java/";
  private static final String TEST = "/src/test/java/";
  private static final String JAVA = ".java";

  private final Path root;
  private final Modules modules;

  TestsFor(Path root) {
    this.root = root;
    this.modules = new Modules(root);
  }

  public static void main(String[] args) throws IOException {
    List<String> changed = new ArrayList<>();
    for (int i = 1; i < args.length; i++) {
      changed.addAll(Files.readAllLines(Path.of(args[i])));
    }
    Selection selection = new TestsFor(Path.of(args[0])).select(changed);
    System.out.println(selection.command());
    selection.unreached().forEach(name -> System.err.println("testsFor: no test reaches " + name));
  }

  Selection select(List<String> changed) {
    Map<String, TreeSet<String>> tests = new LinkedHashMap<>();
    List<String> unreached = new ArrayList<>();
    for (String file : changed.stream().filter(line -> !line.isBlank()).distinct().toList()) {
      List<Test> reached = reach(file);
      reached.forEach(
          test -> tests.computeIfAbsent(test.module, _ -> new TreeSet<>()).add(test.name));
      if (reached.isEmpty()
          && file.contains(MAIN)
          && file.endsWith(JAVA)
          && !file.endsWith("package-info.java")) {
        unreached.add(file);
      }
    }
    return new Selection(command(tests), unreached);
  }

  private String command(Map<String, ? extends Set<String>> tests) {
    StringBuilder line = new StringBuilder("./gradlew");
    for (String module : modules.all()) {
      Set<String> names = tests.get(module);
      if (names != null) {
        line.append(" :").append(module).append(":test");
        names.forEach(name -> line.append(" --tests '").append(name).append('\''));
      }
    }
    return line.toString();
  }

  private List<Test> reach(String file) {
    if (file.contains(TEST) && file.endsWith(JAVA)) {
      return List.of(Test.at(file));
    }
    List<Test> reached = new ArrayList<>();
    boolean isMainClass = file.contains(MAIN) && file.endsWith(JAVA);
    for (Test test :
        tests(file.contains(MAIN) ? modules.dependentsOf(Modules.moduleOf(file)) : modules.all())) {
      if (isMainClass ? namesClass(test, file) : namesPath(test, file)) {
        reached.add(test);
      }
    }
    return reached;
  }

  private static boolean namesClass(Test test, String file) {
    String qualified =
        file.substring(file.indexOf(MAIN) + MAIN.length(), file.length() - JAVA.length())
            .replace('/', '.');
    int dot = qualified.lastIndexOf('.');
    String simple = qualified.substring(dot + 1);
    String pack = dot < 0 ? "" : qualified.substring(0, dot);
    return Pattern.compile(
                "^import (static )?"
                    + Pattern.quote(qualified)
                    + "[.;]|^import "
                    + Pattern.quote(pack)
                    + "\\.\\*;",
                Pattern.MULTILINE)
            .matcher(test.text)
            .find()
        || (test.pack.equals(pack)
            && Pattern.compile("\\b" + Pattern.quote(simple) + "\\b").matcher(test.text).find());
  }

  private static boolean namesPath(Test test, String file) {
    String name = file.substring(file.lastIndexOf('/') + 1);
    return test.text.contains('"' + file + '"') || test.text.contains('"' + name + '"');
  }

  private List<Test> tests(List<String> inModules) {
    List<Test> found = new ArrayList<>();
    for (String module : inModules) {
      Path dir = root.resolve(module + TEST.substring(0, TEST.length() - 1));
      if (Files.isDirectory(dir)) {
        try (Stream<Path> files = Files.walk(dir)) {
          files
              .filter(path -> path.toString().endsWith(JAVA))
              .forEach(path -> found.add(Test.at(root.relativize(path).toString(), read(path))));
        } catch (IOException e) {
          throw new UncheckedIOException("Cannot read " + dir, e);
        }
      }
    }
    return found;
  }

  private static String read(Path path) {
    try {
      return Files.readString(path);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + path, e);
    }
  }

  private record Test(String module, String name, String pack, String text) {

    static Test at(String file) {
      return at(file, "");
    }

    static Test at(String file, String text) {
      String qualified =
          file.substring(file.indexOf(TEST) + TEST.length(), file.length() - JAVA.length())
              .replace('/', '.');
      int dot = qualified.lastIndexOf('.');
      return new Test(
          Modules.moduleOf(file), qualified, dot < 0 ? "" : qualified.substring(0, dot), text);
    }
  }

  record Selection(String command, List<String> unreached) {}
}
