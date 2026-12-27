package dev.hodos.adapter.json;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.advise.Advised;
import dev.hodos.core.advise.Evidence;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.advise.Review;
import dev.hodos.core.finding.Finding;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReviewJsonTest {

  @Test
  void jsonEntryOfEachFindingHoldsTheRecommendationsClearingIt() {
    assertThat(
            new ReviewJson()
                .write(
                    new Review(
                        List.of(
                            new Advised(
                                new Finding("size", "a.md", 1, "page `a.md` holds 18 lines"),
                                List.of(
                                    new Recommendation(
                                        "split-node",
                                        List.of("a.md"),
                                        "divide `a.md`",
                                        List.of("a.md:1: page `a.md` holds 18 lines"),
                                        new Evidence(false, "the split-node ablation"))))),
                        List.of())))
        .startsWith(
            """
            {
              "findings" : [ {
                "gate" : "size",
                "path" : "a.md",
                "line" : 1,
                "message" : "page `a.md` holds 18 lines",
                "advisory" : false,
                "recommendations" : [ {
                  "kind" : "split-node",
            """);
  }
}
