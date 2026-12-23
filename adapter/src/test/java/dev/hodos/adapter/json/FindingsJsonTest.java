package dev.hodos.adapter.json;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.model.Finding;
import java.util.List;
import org.junit.jupiter.api.Test;

class FindingsJsonTest {

  @Test
  void findingsAreOneDocumentHoldingGatePathLineAndMessage() {
    assertThat(
            new FindingsJson()
                .write(
                    List.of(new Finding("links", "README.md", 3, "link `a.md` reaches no file"))))
        .isEqualTo(
            """
            {
              "findings" : [ {
                "gate" : "links",
                "path" : "README.md",
                "line" : 3,
                "message" : "link `a.md` reaches no file"
              } ]
            }
            """);
  }
}
