package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.lang.ProcessBuilder.Redirect;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@Tag("native")
class HodosTest {

  @TempDir private Path root;

  @ParameterizedTest
  @MethodSource("dev.hodos.cli.TestTreeBuilder#standFixtures")
  void nativeBinaryOverTheFixturesPrintsAndExitsAsTheJvmDistribution(String gate, String fixture)
      throws IOException, URISyntaxException, InterruptedException {
    Path tree = new TestTreeBuilder(root).stand(fixture);
    Process jvm =
        new ProcessBuilder(System.getProperty("hodos.jvm"), "check", gate, tree.toString())
            .redirectError(Redirect.DISCARD)
            .start();
    String jvmOut = new String(jvm.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
    Process binary =
        new ProcessBuilder(System.getProperty("hodos.native"), "check", gate, tree.toString())
            .redirectError(Redirect.DISCARD)
            .start();

    String binaryOut = new String(binary.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

    assertThat(binaryOut).isEqualTo(jvmOut);
    assertThat(binary.waitFor()).isEqualTo(jvm.waitFor());
  }

  @Test
  void nativeBinaryPrintsTheCompletionScriptTheJvmPrints()
      throws IOException, InterruptedException {
    Process jvm = new ProcessBuilder(System.getProperty("hodos.jvm"), "completion", "bash").start();
    String jvmOut = new String(jvm.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
    Process binary =
        new ProcessBuilder(System.getProperty("hodos.native"), "completion", "bash").start();

    String binaryOut = new String(binary.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

    assertThat(binaryOut).isEqualTo(jvmOut);
    assertThat(binary.waitFor()).isZero();
  }

  @Test
  void nativeBinaryLoadsTheOpenspecProfileWithNoMissingReflectionOrResource()
      throws IOException, InterruptedException {
    Process binary =
        new ProcessBuilder(
                System.getProperty("hodos.native"),
                "profile",
                "test",
                "openspec",
                Path.of(System.getProperty("hodos.root")).toAbsolutePath().toString())
            .redirectErrorStream(true)
            .start();

    String printed = new String(binary.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

    assertThat(printed).isEmpty();
    assertThat(binary.waitFor()).isZero();
  }
}
