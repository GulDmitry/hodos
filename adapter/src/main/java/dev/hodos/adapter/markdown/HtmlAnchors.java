package dev.hodos.adapter.markdown;

import java.util.List;
import java.util.stream.Stream;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;

/** The anchors one piece of HTML names: every element's id, every link's name, as written. */
final class HtmlAnchors {

  List<String> of(String html) {
    return Jsoup.parseBodyFragment(html).body().select("[id], a[name]").stream()
        .flatMap(HtmlAnchors::named)
        .toList();
  }

  private static Stream<String> named(Element element) {
    String name = element.nameIs("a") ? element.attr("name") : "";
    return Stream.of(element.id(), name).filter(anchor -> !anchor.isEmpty()).distinct();
  }
}
