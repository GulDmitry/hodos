package dev.hodos.adapter.markdown;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class HtmlAnchorsTest {

  private final HtmlAnchors anchors = new HtmlAnchors();

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "<a id=\"install\"></a> | install",
        "<a name=\"install\"></a> | install",
        "<div id=\"install\"> | install",
        "<span id=install> | install",
        "<h2 id='Install'> | Install",
        "<a ID=\"Install&amp;Run\"></a> | Install&Run"
      })
  void anElementWithAnIdOrLinkWithNameIsAnAnchorAsWritten(String html, String anchor) {
    assertThat(anchors.of(html)).containsExactly(anchor);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "<!-- <a id=\"install\"></a> -->",
        "<input name=\"install\">",
        "<a id=\"\"></a>",
        "</a>",
        "<a href=\"#install\">"
      })
  void htmlNamingNoAnchorGivesNone(String html) {
    assertThat(anchors.of(html)).isEmpty();
  }

  @Test
  void everyAnchorOfOneBlockIsReadInItsOrder() {
    assertThat(anchors.of("<div id=\"a\"><a name=\"b\"></a></div>")).containsExactly("a", "b");
  }

  @Test
  void aLinkWithEqualIdAndNameIsOneAnchor() {
    assertThat(anchors.of("<a id=\"install\" name=\"install\"></a>")).containsExactly("install");
  }

  @Test
  void aLinkWithDifferentIdAndNameIsTwoAnchors() {
    assertThat(anchors.of("<a id=\"install\" name=\"setup\"></a>"))
        .containsExactly("install", "setup");
  }
}
