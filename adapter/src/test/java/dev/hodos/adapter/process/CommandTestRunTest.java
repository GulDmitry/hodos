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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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
  void commandReadingItsInputAndFailingWithoutAnyReportEndsNotCompiled() {
    assertThat(
            new CommandTestRun(root, List.of("sh", "-c", "cat; exit 1"), Duration.ofMinutes(1))
                .run("")
                .ending())
        .isEqualTo(TestRun.Ending.NOT_COMPILED);
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "<testsuite><testcase classname=\"A\" name=\"b()\"><error/></testcase></testsuite>"
            + " | true",
        "<testsuite><testcase classname=\"A\" name=\"b()\"><failure/></testcase></testsuite>"
            + " | true",
        "<testsuite><testcase classname=\"A\" name=\"b()\"/></testsuite> | false"
      })
  void testThatErrsOrFailsIsReadAsFailed(String report, boolean failed) throws IOException {
    Files.writeString(root.resolve("report.xml"), report);

    assertThat(
            new CommandTestRun(
                    root,
                    List.of("sh", "-c", "mkdir -p out && cp report.xml out/TEST-A.xml"),
                    Duration.ofMinutes(1))
                .run("")
                .tests())
        .containsExactly(new TestRun.Result("A#b", failed));
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "out/TEST-A.xml | <!DOCTYPE t [<!ENTITY e 'x'>]><testsuite><testcase classname=\"A\""
            + " name=\"b\"/></testsuite>",
        "out/fixture.xml | <testsuite><testcase classname=\"A\" name=\"b\"/></testsuite>"
      })
  void reportHoldingOneDoctypeOrOneFileNotNamedAsOneReportIsNotRead(String file, String text)
      throws IOException {
    Files.writeString(root.resolve("report.xml"), text);

    assertThat(
            new CommandTestRun(
                    root,
                    List.of("sh", "-c", "mkdir -p out && cp report.xml " + file),
                    Duration.ofMinutes(1))
                .run("")
                .tests())
        .isEmpty();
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
