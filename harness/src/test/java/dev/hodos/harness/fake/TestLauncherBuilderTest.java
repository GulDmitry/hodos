package dev.hodos.harness.fake;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TestLauncherBuilderTest {

  @TempDir private Path repository;

  @Test
  void whenManyLaunchersWriteAndRunScriptsAtOnceThenNoneFailsToStartItsScript() {
    int exitsNotZero =
        (int)
            IntStream.range(0, 200)
                .parallel()
                .mapToObj(index ->
                    new TestLauncherBuilder(repository.resolve("r" + index))
                        .run("model-route-guard", "{\"tool_input\":{}}")
                        .exit())
                .filter(exit -> exit != 0 && exit != 2)
                .count();

    assertThat(exitsNotZero).isZero();
  }
}
