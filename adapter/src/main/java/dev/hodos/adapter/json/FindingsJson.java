package dev.hodos.adapter.json;

import dev.hodos.core.finding.Finding;
import java.util.List;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

public final class FindingsJson {

  private final JsonMapper mapper =
      JsonMapper.builder().enable(SerializationFeature.INDENT_OUTPUT).build();

  public String write(List<Finding> findings) {
    return mapper.writeValueAsString(new Report(findings)) + "\n";
  }

  private record Report(List<Finding> findings) {}
}
