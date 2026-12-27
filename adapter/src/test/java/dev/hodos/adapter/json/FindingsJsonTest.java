package dev.hodos.adapter.json;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.finding.Finding;
import java.util.List;
import org.junit.jupiter.api.Test;

class FindingsJsonTest {

  @Test
  void findingsAreOneDocumentHoldingGatePathLineMessageAndAdvisoryMark() {
    assertThat(
            new FindingsJson()
                .write(
                    List.of(
                        new Finding("links", "README.md", 3, "link `a.md` reaches no file"),
                        new Finding("navigability", "README.md", 1, "index page `README.md` links")
                            .asAdvisory())))
        .isEqualTo(
            """
            {
              "findings" : [ {
                "gate" : "links",
                "path" : "README.md",
                "line" : 3,
                "message" : "link `a.md` reaches no file",
                "advisory" : false
              }, {
                "gate" : "navigability",
                "path" : "README.md",
                "line" : 1,
                "message" : "index page `README.md` links",
                "advisory" : true
              } ]
            }
            """);
  }
}
