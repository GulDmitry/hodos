package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

import java.util.SortedMap;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class IndexMetaTest {

  @Test
  void metaHoldsEachSourceAndTheProfileTextByTheirSha256() {
    SortedMap<String, String> texts = new TreeMap<>();
    texts.put("specs/check/spec.md", "a\n");

    IndexMeta meta = IndexMeta.of("abc-25", "openspec@1", "a\n", texts);

    assertThat(meta.schema()).isEqualTo(4);
    assertThat(meta.tool()).isEqualTo("abc-25");
    assertThat(meta.profile()).isEqualTo("openspec@1");
    assertThat(meta.profileHash())
        .isEqualTo("87428fc522803d31065e7bce3cf03fe475096631e5e07bbd7a0fde60c4cf25c7");
    assertThat(meta.sources())
        .containsExactly(
            entry(
                "specs/check/spec.md",
                "87428fc522803d31065e7bce3cf03fe475096631e5e07bbd7a0fde60c4cf25c7"));
  }

  @Test
  void hashIsEqualForEqualMetaAndDiffersWhenOneSourceDiffers() {
    SortedMap<String, String> texts = new TreeMap<>();
    texts.put("specs/check/spec.md", "a\n");
    SortedMap<String, String> changed = new TreeMap<>();
    changed.put("specs/check/spec.md", "b\n");

    String hash = IndexMeta.of("abc-25", "openspec@1", "", texts).hash();

    assertThat(hash)
        .isEqualTo(IndexMeta.of("abc-25", "openspec@1", "", texts).hash())
        .isNotEqualTo(IndexMeta.of("abc-25", "openspec@1", "", changed).hash())
        .hasSize(64);
  }

  @Test
  void anotherToolKeyGivesAnotherMetaHash() {
    SortedMap<String, String> texts = new TreeMap<>();

    String hash = IndexMeta.of("abc-25", "openspec@1", "", texts).hash();

    assertThat(hash).isNotEqualTo(IndexMeta.of("abd-25", "openspec@1", "", texts).hash());
  }
}
