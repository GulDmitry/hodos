package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.cli.compose.CachedGates;
import dev.hodos.cli.compose.ConfigurationAssembly;
import dev.hodos.core.cache.NoCache;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.port.SpecTree;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CachedGatesTest {

  @TempDir private Path root;

  @Test
  void aCheckKeepsItsEntriesUnderTheTreesCacheFolder() throws IOException {
    Files.createDirectories(root.resolve("src/main/java"));
    Files.writeString(root.resolve("src/main/java/Order.java"), "class Order {}\n");
    Files.writeString(root.resolve("hodos.yml"), "code: {sources: [src/main/java]}\n");
    Files.writeString(root.resolve("README.md"), "# hodos\n");

    Hodos.commandLine()
        .setOut(new PrintWriter(new StringWriter()))
        .execute("check", root.toString());

    assertThat(root.resolve(".hodos/cache/CACHEDIR.TAG")).exists();
    try (Stream<Path> entries = Files.list(root.resolve(".hodos/cache"))) {
      assertThat(entries.map(entry -> entry.getFileName().toString()))
          .filteredOn(name -> name.matches("[0-9a-f]{64}"))
          .isNotEmpty();
    }
  }

  @Test
  void noCacheReadsAndWritesNothingUnderTheCacheFolder() throws IOException {
    Files.writeString(root.resolve("README.md"), "# hodos\n");

    Hodos.commandLine()
        .setOut(new PrintWriter(new StringWriter()))
        .execute("check", "--no-cache", root.toString());

    assertThat(root.resolve(".hodos/cache")).doesNotExist();
  }

  @Test
  void aSecondCheckOverAnUnchangedTreePrintsTheSameFindingsAndNotices() throws IOException {
    Files.writeString(root.resolve("README.md"), "# hodos\n\n[gone](missing.md)\n");
    Files.writeString(root.resolve("notes.md"), "# Notes\n");
    StringWriter firstOut = new StringWriter();
    StringWriter firstErr = new StringWriter();
    StringWriter secondOut = new StringWriter();
    StringWriter secondErr = new StringWriter();
    Hodos.commandLine()
        .setOut(new PrintWriter(firstOut))
        .setErr(new PrintWriter(firstErr))
        .execute("check", root.toString());

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(secondOut))
            .setErr(new PrintWriter(secondErr))
            .execute("check", root.toString());

    assertThat(exit).isOne();
    assertThat(secondOut.toString()).contains("[links]").isEqualTo(firstOut.toString());
    assertThat(secondErr.toString()).contains("matches no document").isEqualTo(firstErr.toString());
  }

  @Test
  void aFileCreatedOutsideTheTreeWhereBrokenLinkPointedClearsItsFinding() throws IOException {
    Path tree = Files.createDirectories(root.resolve("tree"));
    Files.writeString(tree.resolve("README.md"), "# hodos\n\n[out](../outside.md)\n");
    StringWriter first = new StringWriter();
    StringWriter second = new StringWriter();
    Hodos.commandLine().setOut(new PrintWriter(first)).execute("check", tree.toString());
    Files.writeString(root.resolve("outside.md"), "# Outside\n");

    Hodos.commandLine().setOut(new PrintWriter(second)).execute("check", tree.toString());

    assertThat(first.toString()).contains("[links]");
    assertThat(second.toString()).doesNotContain("[links]");
  }

  @ParameterizedTest
  @CsvSource({
    "leak-terms.local.txt, ACME, leaks",
    ".cursor/rules/style.mdc, Use tabs.\u200B, hidden",
    "agnix.json, '{\"version\": \"0.66.2\", \"diagnostics\": [{\"level\": \"error\","
        + " \"rule\": \"AS-001\", \"file\": \"AGENTS.md\", \"line\": 1, \"column\": 1,"
        + " \"message\": \"No front matter\"}]}', agents"
  })
  void fileOutsideTheSourcesWrittenAfterWarmRunIsReportedByItsGate(
      String file, String text, String gate) throws IOException {
    Files.createDirectories(root.resolve(".git"));
    Files.writeString(root.resolve(".gitignore"), "*.local.txt\n");
    Files.writeString(root.resolve("README.md"), "# ACME notes\n");
    Files.writeString(root.resolve("hodos.yml"), "agents: {report: agnix.json}\n");
    Files.writeString(root.resolve("agnix.json"), "{\"version\": \"0.66.2\", \"diagnostics\": []}");
    Hodos.commandLine()
        .setOut(new PrintWriter(new StringWriter()))
        .execute("check", root.toString());
    Files.createDirectories(Objects.requireNonNull(root.resolve(file).getParent()));
    Files.writeString(root.resolve(file), text);
    StringWriter out = new StringWriter();

    int exit = Hodos.commandLine().setOut(new PrintWriter(out)).execute("check", root.toString());

    assertThat(exit).isOne();
    assertThat(out.toString()).contains("[" + gate + "]");
  }

  @Test
  void noCacheEntryHoldsLeakTerm() throws IOException {
    Files.createDirectories(root.resolve(".git"));
    Files.writeString(root.resolve(".gitignore"), "*.local.txt\n");
    Files.writeString(root.resolve("leak-terms.local.txt"), "ACME\n");
    Files.writeString(root.resolve("README.md"), "# hodos\n\n[gone](ACME.md)\n");

    Hodos.commandLine()
        .setOut(new PrintWriter(new StringWriter()))
        .execute("check", root.toString());

    Files.createDirectories(root.resolve(".hodos/cache"));
    try (Stream<Path> entries = Files.walk(root.resolve(".hodos/cache"))) {
      assertThat(entries.filter(Files::isRegularFile))
          .allSatisfy(entry -> assertThat(Files.readString(entry)).doesNotContain("ACME"));
    }
  }

  @Test
  void aSingleGateRunWritesNoRunEntry() throws IOException {
    Files.writeString(root.resolve("README.md"), "# hodos\n\n[gone](missing.md)\n");

    Hodos.commandLine()
        .setOut(new PrintWriter(new StringWriter()))
        .execute("check", "links", root.toString());

    assertThat(root.resolve(".hodos/cache")).doesNotExist();
  }

  @Test
  void aSecondAdviseOverAnUnchangedTreePrintsTheSameAdvice()
      throws IOException, URISyntaxException {
    Path tree = new TestTreeBuilder(root).stand("advise");
    StringWriter first = new StringWriter();
    StringWriter second = new StringWriter();
    Hodos.commandLine().setOut(new PrintWriter(first)).execute("advise", tree.toString());

    Hodos.commandLine().setOut(new PrintWriter(second)).execute("advise", tree.toString());

    assertThat(second.toString()).contains("flatten-index").isEqualTo(first.toString());
    try (Stream<Path> entries = Files.list(tree.resolve(".hodos/cache"))) {
      assertThat(entries.map(entry -> entry.getFileName().toString()))
          .filteredOn(name -> name.matches("[0-9a-f]{64}"))
          .hasSize(2);
    }
  }

  @Test
  void adviceIsComputedAgainWhileLeakIsReported() throws IOException, URISyntaxException {
    Path tree = new TestTreeBuilder(root).stand("advise");
    Files.writeString(tree.resolve("leak-terms.local.txt"), "orders\n");
    StringWriter uncached = new StringWriter();
    StringWriter cached = new StringWriter();
    Hodos.commandLine()
        .setOut(new PrintWriter(uncached))
        .execute("advise", "--no-cache", tree.toString());

    Hodos.commandLine().setOut(new PrintWriter(cached)).execute("advise", tree.toString());

    assertThat(cached.toString()).contains("flatten-index").isEqualTo(uncached.toString());
    assertThat(tree.resolve(".hodos/cache")).doesNotExist();
  }

  @Test
  void noCacheStillWritesTheIndex() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");

    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(new StringWriter()))
            .execute("index", "--no-cache", root.toString());

    assertThat(exit).isZero();
    assertThat(root.resolve(".hodos/index.json")).exists();
    assertThat(root.resolve(".hodos/cache")).doesNotExist();
  }

  @Test
  void whenGatesRunAtOnceThenTheResultsAreInGateOrderAndEqualTheSerialRun() throws IOException {
    SpecTree tree =
        new ConfigurationAssembly()
            .tree(
                root,
                new ConfigurationAssembly()
                    .reader(root, new ConfigurationAssembly().configuration(root)));
    CountDownLatch together = new CountDownLatch(2);
    List<Gate> gates =
        List.of(
            new FakeGate("one", together),
            new FakeGate("two", together),
            new FakeGate("three", new CountDownLatch(0)));

    List<GateResult> results = new CachedGates(new NoCache(), "key").run(gates, tree, false);

    assertThat(results)
        .containsExactly(
            GateResult.of(List.of(new Finding("one", "a.md", 1, "found"))),
            GateResult.of(List.of(new Finding("two", "a.md", 1, "found"))),
            GateResult.of(List.of(new Finding("three", "a.md", 1, "found"))));
  }

  @Test
  void whenOneGateFailsThenTheRunFailsWithThatGatesError() {
    SpecTree tree =
        new ConfigurationAssembly()
            .tree(
                root,
                new ConfigurationAssembly()
                    .reader(root, new ConfigurationAssembly().configuration(root)));
    Gate failing =
        new Gate() {
          @Override
          public String id() {
            return "failing";
          }

          @Override
          public GateResult run(SpecTree asked) {
            throw new IllegalStateException("gate failing broke");
          }
        };

    assertThatThrownBy(() ->
            new CachedGates(new NoCache(), "key")
                .run(List.of(failing, new FakeGate("fine", new CountDownLatch(0))), tree, false))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("gate failing broke");
  }

  private record FakeGate(String id, CountDownLatch together) implements Gate {

    @Override
    public GateResult run(SpecTree tree) {
      together.countDown();
      long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
      while (together.getCount() > 0 && System.nanoTime() < deadline) {
        Thread.onSpinWait();
      }
      if (together.getCount() > 0) {
        throw new IllegalStateException("gate " + id + " ran alone");
      }
      return GateResult.of(List.of(new Finding(id, "a.md", 1, "found")));
    }
  }
}
