package dev.hodos.adapter.process;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.port.TestRun;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CommandTestRunTest {

  private final List<String> tests =
      List.of(
          "sh",
          "-c",
          "mkdir -p build && if grep -q 'size = 0' src/Cart.java; then f='<failure/>'; fi;"
              + " printf '<testsuite><testcase classname=\"CartTest\" name=\"holds()\">%s"
              + "</testcase></testsuite>' \"$f\" > build/TEST-CartTest.xml");
  @TempDir private Path root;

  @BeforeEach
  void tree() throws IOException {
    Files.createDirectories(root.resolve("src"));
    Files.createDirectories(root.resolve(".git"));
    Files.createDirectories(root.resolve("build"));
    Files.writeString(root.resolve("src/Cart.java"), "class Cart {\n  int size = 1;\n}\n");
    Files.writeString(
        root.resolve("build/TEST-Stale.xml"),
        "<testsuite><testcase classname=\"Stale\" name=\"old\"/></testsuite>");
  }

  @Test
  void mutantIsAppliedInCopyItsKillingTestReadAndTheTreeLeftAsItWas() throws IOException {
    TestRun.Report report =
        new CommandTestRun(root, tests, Duration.ofMinutes(1))
            .run(
                """
                --- a/src/Cart.java
                +++ b/src/Cart.java
                @@ -1,3 +1,3 @@
                 class Cart {
                -  int size = 1;
                +  int size = 0;
                 }
                """);

    assertThat(report)
        .isEqualTo(
            new TestRun.Report(
                TestRun.Ending.RAN, List.of(new TestRun.Result("CartTest#holds", true))));
    assertThat(root.resolve("src/Cart.java")).hasContent("class Cart {\n  int size = 1;\n}\n");
  }

  @Test
  void emptyDiffRunsTheTreeAsItIs() {
    assertThat(new CommandTestRun(root, tests, Duration.ofMinutes(1)).run("").failed()).isEmpty();
  }

  @Test
  void diffWhoseContextTheFileLacksEndsNotApplied() {
    assertThat(
            new CommandTestRun(root, tests, Duration.ofMinutes(1))
                .run(
                    """
                    --- a/src/Cart.java
                    +++ b/src/Cart.java
                    @@ -1,3 +1,3 @@
                     class Cart {
                    -  int size = 1;
                    +  int size = 0;
                     }
                    """
                        .replace(" class Cart {", " class Order {"))
                .ending())
        .isEqualTo(TestRun.Ending.NOT_APPLIED);
  }

  @Test
  void commandFailingWithoutAnyReportEndsNotCompiled() {
    assertThat(
            new CommandTestRun(root, List.of("sh", "-c", "exit 1"), Duration.ofMinutes(1))
                .run("")
                .ending())
        .isEqualTo(TestRun.Ending.NOT_COMPILED);
  }

  @Test
  void commandStillRunningAtTheTimeLimitEndsTimedOut() {
    assertThat(
            new CommandTestRun(root, List.of("sh", "-c", "sleep 30"), Duration.ZERO)
                .run("")
                .ending())
        .isEqualTo(TestRun.Ending.TIMED_OUT);
  }

  @Test
  void noConfiguredCommandIsRefusedNamingTheKey() {
    assertThatThrownBy(() -> new CommandTestRun(root, List.of(), Duration.ofMinutes(1)))
        .isInstanceOf(ConfigurationException.class)
        .hasMessageContaining("`proof.command`");
  }

  @Test
  void pathsAreTheFilesTheDiffChanges() {
    assertThat(
            new CommandTestRun(root, tests, Duration.ofMinutes(1))
                .paths(
                    """
                    --- a/src/Cart.java
                    +++ b/src/Cart.java
                    @@ -1,3 +1,3 @@
                     class Cart {
                    -  int size = 1;
                    +  int size = 0;
                     }
                    """))
        .containsExactly("src/Cart.java");
  }
}
