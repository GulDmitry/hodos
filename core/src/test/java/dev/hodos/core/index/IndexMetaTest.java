package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

import java.util.SortedMap;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class IndexMetaTest {

  @Test
  void metaHoldsEachSourceByItsSha256AndTheProfile() {
    SortedMap<String, String> texts = new TreeMap<>();
    texts.put("specs/check/spec.md", "a\n");

    IndexMeta meta = IndexMeta.of("openspec@1", texts);

    assertThat(meta.schema()).isOne();
    assertThat(meta.profile()).isEqualTo("openspec@1");
    assertThat(meta.sources())
        .containsExactly(
            entry(
                "specs/check/spec.md",
                "87428fc522803d31065e7bce3cf03fe475096631e5e07bbd7a0fde60c4cf25c7"));
  }
}
