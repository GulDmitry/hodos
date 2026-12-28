package dev.hodos.adapter.json;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.fuzz.TestMutatedTextBuilder;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;
import org.junit.jupiter.api.Test;

class GateResultsJsonTest {

  @Test
  void whatIsWrittenIsReadBackEqual() {
    Map<String, GateResult> results = new LinkedHashMap<>();
    results.put(
        "links",
        GateResult.of(List.of(new Finding("links", "a.md", 3, "link `b.md` reaches no file"))));
    results.put(
        "size",
        new GateResult(
            List.of(new Finding("size", "a.md", 1, "page `a.md` holds 900 lines", true)),
            List.of("the profile gives no requirements")));
    SortedMap<String, Boolean> asked = new TreeMap<>(Map.of("../b.md", false, "a.md", true));
    GateResultsJson json = new GateResultsJson();

    GateResultsJson.Kept read = json.read(json.write(results, asked)).orElseThrow();

    assertThat(read.results()).containsExactlyEntriesOf(results);
    assertThat(read.asked()).containsExactlyEntriesOf(asked);
  }

  @Provide
  Arbitrary<String> texts() {
    return new TestMutatedTextBuilder(TestMutatedTextBuilder.STORED).build();
  }

  @Property(seed = "97")
  boolean whenStoredTextIsAnyTextThenTheReaderGivesValueOrMiss(@ForAll("texts") String text) {
    new GateResultsJson().read(text);
    return true;
  }
}
