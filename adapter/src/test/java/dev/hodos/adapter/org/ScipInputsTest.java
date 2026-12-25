package dev.hodos.adapter.org;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.org.Mount;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ScipInputsTest {

  private final List<Mount> mounts =
      List.of(new Mount("api", "code/api", Optional.empty(), Optional.empty(), Optional.empty()));

  @Test
  void indexUnderAMountsFolderIsPairedWithThatMount() {
    var inputs = ScipInputs.of(Map.of("code/api/index.scip", new byte[] {1}), mounts);

    assertThat(inputs)
        .singleElement()
        .satisfies(input -> {
          assertThat(input.mount()).isEqualTo("api");
          assertThat(input.root()).isEqualTo("code/api");
          assertThat(input.file()).isEqualTo("code/api/index.scip");
        });
  }

  @Test
  void indexOutsideEveryMountIsLeftOut() {
    assertThat(ScipInputs.of(Map.of("other/index.scip", new byte[] {1}), mounts)).isEmpty();
  }
}
