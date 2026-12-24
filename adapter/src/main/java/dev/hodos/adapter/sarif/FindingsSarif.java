package dev.hodos.adapter.sarif;

import com.fasterxml.jackson.annotation.JsonProperty;
import dev.hodos.core.model.Finding;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.SequencedMap;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

public final class FindingsSarif {

  private static final String SCHEMA =
      "https://docs.oasis-open.org/sarif/sarif/v2.1.0/errata01/os/schemas/sarif-schema-2.1.0.json";
  private static final String DIGEST = "SHA-256";

  private final JsonMapper mapper =
      JsonMapper.builder().enable(SerializationFeature.INDENT_OUTPUT).build();
  private final Driver driver;

  public FindingsSarif(String version, SequencedMap<String, String> rules) {
    driver =
        new Driver(
            "hodos",
            version,
            rules.entrySet().stream()
                .map(rule -> new Rule(rule.getKey(), new Text(rule.getValue())))
                .toList());
  }

  public String write(List<Finding> findings) {
    return mapper.writeValueAsString(
            new Log(
                SCHEMA,
                "2.1.0",
                List.of(
                    new Run(
                        new Tool(driver), findings.stream().map(FindingsSarif::result).toList()))))
        + "\n";
  }

  private static Result result(Finding finding) {
    return new Result(
        finding.gate(),
        finding.advisory() ? "note" : "error",
        new Text(finding.message()),
        List.of(
            new Location(
                new PhysicalLocation(
                    new ArtifactLocation(uri(finding.path()), "%SRCROOT%"),
                    new Region(Math.max(1, finding.line()))))),
        Map.of(
            "findingHash/v1",
            sha256(finding.gate() + "\n" + finding.path() + "\n" + finding.message())));
  }

  private static String uri(String path) {
    try {
      return new URI(null, null, path, null).toASCIIString();
    } catch (URISyntaxException e) {
      throw new IllegalArgumentException("Path `" + path + "` is no URI reference", e);
    }
  }

  private static String sha256(String text) {
    try {
      return HexFormat.of()
          .formatHex(
              MessageDigest.getInstance(DIGEST).digest(text.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("No " + DIGEST + " on this Java platform", e);
    }
  }

  private record Log(@JsonProperty("$schema") String schema, String version, List<Run> runs) {}

  private record Run(Tool tool, List<Result> results) {}

  private record Tool(Driver driver) {}

  private record Driver(String name, String version, List<Rule> rules) {}

  private record Rule(String id, Text shortDescription) {}

  private record Text(String text) {}

  private record Result(
      String ruleId,
      String level,
      Text message,
      List<Location> locations,
      @JsonProperty("partialFingerprints") Map<String, String> fingerprints) {}

  private record Location(PhysicalLocation physicalLocation) {}

  private record PhysicalLocation(ArtifactLocation artifactLocation, Region region) {}

  private record ArtifactLocation(String uri, String uriBaseId) {}

  private record Region(int startLine) {}
}
