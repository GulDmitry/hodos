package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.EdgeKind;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ForwardingIndexReadsTest {

  @Test
  void whenReadsAreAskedThroughForwardingViewThenTheWrappedIndexAnswers() {
    Index index =
        new TestRoutesBuilder(
                new TestIndexBuilder()
                    .capability("check", "specs/check/spec.md", "gates read trees")
                    .requirement(
                        "specs/check/spec.md",
                        "Gates read trees",
                        3,
                        "check: A gate SHALL read its tree.")
                    .term("gate", "check")
                    .edge("check#capability:check", EdgeKind.MENTIONS, "check#requirement:gates"))
            .route("src/**", "check")
            .build();
    IndexReads reads = new FakeCountingIndexReads(index);

    assertThat(reads.node("check#capability:check"))
        .isEqualTo(index.node("check#capability:check"));
    assertThat(reads.node("check#capability:check")).isPresent();
    assertThat(reads.edges("check#requirement:gates", Optional.empty(), 0, 5))
        .isEqualTo(index.edges("check#requirement:gates", Optional.empty(), 0, 5))
        .isNotEmpty();
    assertThat(reads.terms("gate")).isEqualTo(index.terms("gate")).isNotEmpty();
    assertThat(reads.routes("")).isEqualTo(index.routes("")).isNotEmpty();
    assertThat(reads.requirements("", 5)).isEqualTo(index.requirements("", 5)).isNotEmpty();
    assertThat(reads.capabilities("", 5)).isEqualTo(index.capabilities("", 5)).isNotEmpty();
    assertThat(reads.fileNodes("specs/check/spec.md"))
        .isEqualTo(index.fileNodes("specs/check/spec.md"))
        .isNotEmpty();
    assertThat(reads.stats()).isEqualTo(index.stats());
    assertThat(reads.flatStats()).isEqualTo(index.flatStats()).isPresent();
  }
}
