package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.process.Program;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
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
      throws IOException, URISyntaxException {
    Path tree = new TestTreeBuilder(root).stand(fixture);

    Program.Run jvm =
        Program.command(List.of(System.getProperty("hodos.jvm")), Duration.ofMinutes(5))
            .run(Path.of("."), List.of("check", gate, tree.toString()))
            .orElseThrow();
    Program.Run binary =
        Program.command(List.of(System.getProperty("hodos.native")), Duration.ofMinutes(5))
            .run(Path.of("."), List.of("check", gate, tree.toString()))
            .orElseThrow();

    assertThat(binary.output()).isEqualTo(jvm.output());
    assertThat(binary.exit()).isEqualTo(jvm.exit());
  }

  @Test
  void nativeBinaryPrintsTheCompletionScriptTheJvmPrints() {
    Program.Run jvm =
        Program.command(List.of(System.getProperty("hodos.jvm")), Duration.ofMinutes(5))
            .run(Path.of("."), List.of("completion", "bash"))
            .orElseThrow();
    Program.Run binary =
        Program.command(List.of(System.getProperty("hodos.native")), Duration.ofMinutes(5))
            .run(Path.of("."), List.of("completion", "bash"))
            .orElseThrow();

    assertThat(binary.output()).isEqualTo(jvm.output());
    assertThat(binary.exit()).isZero();
  }

  @Test
  void nativeBinaryLoadsTheOpenspecProfileWithNoMissingReflectionOrResource() {
    Program.Run binary =
        Program.command(List.of(System.getProperty("hodos.native")), Duration.ofMinutes(5))
            .run(
                Path.of("."),
                List.of(
                    "profile",
                    "test",
                    "openspec",
                    Path.of(System.getProperty("hodos.root")).toAbsolutePath().toString()))
            .orElseThrow();

    assertThat(binary.output() + binary.error()).isEmpty();
    assertThat(binary.exit()).isZero();
  }
}
