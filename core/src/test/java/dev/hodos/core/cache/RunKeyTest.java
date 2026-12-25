package dev.hodos.core.cache;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RunKeyTest {

  @ParameterizedTest
  @CsvSource({
    "key-2, 'profile: openspec', meta-1, ''",
    "key-1, 'profile: other', meta-1, ''",
    "key-1, 'profile: openspec', meta-2, ''",
    "key-1, 'profile: openspec', meta-1, 3f2a9c1"
  })
  void aChangeToAnyInputChangesTheRunKey(
      String tool, String configuration, String meta, String earlier) {
    RunKey before = RunKey.of("key-1", "profile: openspec", "meta-1", "");

    RunKey after = RunKey.of(tool, configuration, meta, earlier);

    assertThat(after.value()).isNotEqualTo(before.value());
  }
}
