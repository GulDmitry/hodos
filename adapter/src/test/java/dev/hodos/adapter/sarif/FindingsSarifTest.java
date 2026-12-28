package dev.hodos.adapter.sarif;

import static org.assertj.core.api.Assertions.assertThat;

import com.networknt.schema.InputFormat;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SchemaRegistryConfig;
import com.networknt.schema.SpecificationVersion;
import dev.hodos.core.finding.Finding;
import java.io.InputStream;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class FindingsSarifTest {

  @Test
  void theLogOfOneFindingValidatesAgainstTheSarifSchema() throws Exception {
    String log =
        new FindingsSarif("1.2.0", new TreeMap<>(Map.of("links", "Every link resolves.")))
            .write(List.of(new Finding("links", "docs/a b.md", 3, "link `c.md` reaches no file")));
    try (InputStream schema = getClass().getResourceAsStream("/sarif-schema-2.1.0.json")) {
      assertThat(
              SchemaRegistry.withDefaultDialect(
                      SpecificationVersion.DRAFT_4,
                      builder ->
                          builder.schemaRegistryConfig(
                              SchemaRegistryConfig.builder()
                                  .locale(Locale.ROOT)
                                  .formatAssertionsEnabled(true)
                                  .build()))
                  .getSchema(schema)
                  .validate(log, InputFormat.JSON))
          .isEmpty();
    }
    JsonNode result = JsonMapper.builder().build().readTree(log).at("/runs/0/results/0");
    assertThat(
            List.of(
                result.at("/ruleId").asString(),
                result.at("/message/text").asString(),
                result.at("/locations/0/physicalLocation/artifactLocation/uri").asString(),
                result.at("/locations/0/physicalLocation/region/startLine").asString()))
        .containsExactly("links", "link `c.md` reaches no file", "docs/a%20b.md", "3");
  }

  @Test
  void aRunWithNoFindingHoldsEveryGateAsRule() {
    JsonNode driver =
        JsonMapper.builder()
            .build()
            .readTree(
                new FindingsSarif(
                        "1.2.0",
                        new TreeMap<>(
                            Map.of(
                                "links", "Every link resolves.",
                                "reachable", "Every document is reached.")))
                    .write(List.of()))
            .at("/runs/0/tool/driver");
    assertThat(
            List.of(
                driver.at("/name").asString(),
                driver.at("/version").asString(),
                driver.at("/rules/0/id").asString(),
                driver.at("/rules/1/shortDescription/text").asString()))
        .containsExactly("hodos", "1.2.0", "links", "Every document is reached.");
  }

  @Test
  void advisoryFindingIsNoteAndGatingOneError() {
    JsonNode results =
        JsonMapper.builder()
            .build()
            .readTree(
                new FindingsSarif("1.2.0", new TreeMap<>())
                    .write(
                        List.of(
                            new Finding("links", "a.md", 3, "link `c.md` reaches no file"),
                            new Finding("navigability", "a.md", 1, "too deep").asAdvisory())))
            .at("/runs/0/results");
    assertThat(List.of(results.at("/0/level").asString(), results.at("/1/level").asString()))
        .containsExactly("error", "note");
  }

  @Test
  void aFindingMovedThreeLinesKeepsItsFingerprint() {
    JsonNode results =
        JsonMapper.builder()
            .build()
            .readTree(
                new FindingsSarif("1.2.0", new TreeMap<>())
                    .write(
                        List.of(
                            new Finding("links", "a.md", 3, "link `c.md` reaches no file"),
                            new Finding("links", "a.md", 6, "link `c.md` reaches no file"),
                            new Finding("links", "a.md", 6, "link `d.md` reaches no file"))))
            .at("/runs/0/results");
    assertThat(results.at("/0/partialFingerprints"))
        .isEqualTo(results.at("/1/partialFingerprints"))
        .isNotEqualTo(results.at("/2/partialFingerprints"));
  }

  @Test
  void theSameFindingsTwiceGiveTheSameBytes() {
    List<Finding> findings =
        List.of(new Finding("links", "a.md", 3, "link `c.md` reaches no file"));
    assertThat(new FindingsSarif("1.2.0", new TreeMap<>()).write(findings))
        .isEqualTo(new FindingsSarif("1.2.0", new TreeMap<>()).write(findings));
  }
}
