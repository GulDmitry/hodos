package dev.hodos.core.change;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.cache.Sha256;
import dev.hodos.core.finding.Stamp;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import java.util.List;
import org.junit.jupiter.api.Test;

class StampsTest {

  @Test
  void testOfRequirementIsStampedWithTheFingerprintOfThatRequirement() {
    assertThat(
            new Stamps(_ -> false)
                .of(
                    TestRevisionBuilder.pay()
                        .edge("#test:t1", EdgeKind.TESTS, "pay#requirement:post", "t")
                        .tree())
                .keySet())
        .containsExactly(
            new Stamp(
                "#test:t1", "tests", "pay#requirement:post", Sha256.of("The system SHALL post.")));
  }

  @Test
  void requirementSpecifyingFactIsStampedByItsOwnFingerprint() {
    assertThat(
            new Stamps(_ -> false)
                .of(
                    TestRevisionBuilder.pay()
                        .node("#field:price", NodeKind.CODE_SYMBOL, "pay.md")
                        .edge("pay#requirement:charge", EdgeKind.SPECIFIES, "#field:price", "price")
                        .tree())
                .keySet())
        .containsExactly(
            new Stamp(
                "pay#requirement:charge",
                "specifies",
                "#field:price",
                Sha256.of("The system SHALL charge.")));
  }

  @Test
  void factSpecifyingRequirementIsStampedByTheFingerprintOfThatRequirement() {
    assertThat(
            new Stamps(_ -> false)
                .of(
                    TestRevisionBuilder.pay()
                        .page("price.md", "price: integer")
                        .node("#field:price", NodeKind.CODE_SYMBOL, "price.md")
                        .edge("#field:price", EdgeKind.SPECIFIES, "pay#requirement:post", "post")
                        .tree())
                .keySet())
        .containsExactly(
            new Stamp(
                "#field:price",
                "specifies",
                "pay#requirement:post",
                Sha256.of("The system SHALL post.")));
  }

  @Test
  void requirementNamingCodeSymbolIsStampedAndOneNamingAnythingElseIsNot() {
    assertThat(
            new Stamps(_ -> false)
                .of(
                    TestRevisionBuilder.pay()
                        .node("#code:Ledger", NodeKind.CODE_SYMBOL, "pay.md")
                        .edge("pay#requirement:post", EdgeKind.MENTIONS, "#code:Ledger", "Ledger")
                        .edge("pay#requirement:charge", EdgeKind.MENTIONS, "#glob:src/**", "src")
                        .tree())
                .keySet())
        .containsExactly(
            new Stamp(
                "pay#requirement:post",
                "mentions",
                "#code:Ledger",
                Sha256.of("The system SHALL post.")));
  }

  @Test
  void linkWhoseSpecificationEndIsNotInTheGraphGivesNoStamp() {
    assertThat(
            new Stamps(_ -> false)
                .of(
                    TestRevisionBuilder.pay()
                        .edge("#test:t1", EdgeKind.TESTS, "pay#requirement:gone", "t")
                        .tree()))
        .isEmpty();
  }

  @Test
  void linkWrittenInAnExemptFileGivesNoStamp() {
    assertThat(
            new Stamps(file -> file.equals("s.md"))
                .of(
                    TestRevisionBuilder.pay()
                        .edge("#test:t1", EdgeKind.TESTS, "pay#requirement:post", "t")
                        .tree()))
        .isEmpty();
  }

  @Test
  void linkWrittenInFileThatIsNotExemptKeepsItsSpan() {
    assertThat(
            new Stamps(file -> file.equals("other.md"))
                    .of(
                        TestRevisionBuilder.pay()
                            .edge("#test:t1", EdgeKind.TESTS, "pay#requirement:post", "t")
                            .tree())
                    .values()
                    .stream()
                    .map(span -> span.file())
                    .toList())
        .isEqualTo(List.of("s.md"));
  }
}
