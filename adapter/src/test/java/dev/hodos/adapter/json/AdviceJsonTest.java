package dev.hodos.adapter.json;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.fuzz.TestMutatedTextBuilder;
import dev.hodos.core.advise.Evidence;
import dev.hodos.core.advise.Recommendation;
import java.util.List;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;
import org.junit.jupiter.api.Test;

class AdviceJsonTest {

  @Test
  void jsonEntryHoldsKindTargetsChangeClearsAndEvidence() {
    assertThat(
            new AdviceJson()
                .write(
                    List.of(
                        new Recommendation(
                            "split-node",
                            List.of("a.md"),
                            "divide `a.md`",
                            List.of("a.md:1: page `a.md` holds 900 lines"),
                            new Evidence(false, "the split-node ablation")))))
        .isEqualTo(
            """
            {
              "recommendations" : [ {
                "kind" : "split-node",
                "targets" : [ "a.md" ],
                "change" : "divide `a.md`",
                "clears" : [ "a.md:1: page `a.md` holds 900 lines" ],
                "evidence" : {
                  "measured" : false,
                  "harmful" : false,
                  "source" : "the split-node ablation"
                }
              } ]
            }
            """);
  }

  @Test
  void whatIsWrittenIsReadBackEqual() {
    List<Recommendation> recommendations =
        List.of(
            new Recommendation(
                "split-node",
                List.of("a.md"),
                "divide `a.md`",
                List.of("a.md:1: page `a.md` holds 900 lines"),
                new Evidence(true, true, "the split-node ablation")));
    AdviceJson json = new AdviceJson();

    List<Recommendation> read = json.read(json.write(recommendations)).orElseThrow();

    assertThat(read).isEqualTo(recommendations);
  }

  @Provide
  Arbitrary<String> texts() {
    return new TestMutatedTextBuilder(TestMutatedTextBuilder.STORED).build();
  }

  @Property(seed = "97")
  boolean whenStoredTextIsAnyTextThenTheReaderGivesValueOrMiss(@ForAll("texts") String text) {
    new AdviceJson().read(text);
    return true;
  }
}
