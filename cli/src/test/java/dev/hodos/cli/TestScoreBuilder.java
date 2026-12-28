package dev.hodos.cli;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

final class TestScoreBuilder {

  private final Path root;

  TestScoreBuilder(Path root) {
    this.root = root;
  }

  void tree() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(root.resolve("hodos.yml"), "nav: {arms: [oracle]}\n");
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    Files.createDirectories(root.resolve("cases"));
    Files.writeString(
        root.resolve("cases/a.yml"),
        """
        id: a
        task: What does a gate do?
        gold: ['check#requirement:gates']
        class: single
        owes: nav#cases
        """);
    Files.writeString(
        root.resolve("cases/b.yml"),
        """
        id: b
        task: What does a gate read?
        gold: ['check#requirement:gates']
        class: single
        owes: nav#cases
        """);
  }

  void run(String out, String cases) {
    Hodos.commandLine()
        .setOut(new PrintWriter(new StringWriter()))
        .execute(
            "nav",
            "run",
            root.resolve("cases").toString(),
            "--tree",
            root.toString(),
            "--arm",
            "oracle",
            "--cases",
            cases,
            "--out",
            root.resolve(out).toString());
  }

  void costing(String out, int input) throws IOException {
    try (Stream<Path> stored = Files.walk(root.resolve(out))) {
      for (Path file : stored.filter(path -> path.toString().endsWith(".json")).toList()) {
        Files.writeString(
            file,
            Files.readString(file)
                .replaceAll("\"inputTokens\"\\s*:\\s*0", "\"inputTokens\": " + input));
      }
    }
  }
}
