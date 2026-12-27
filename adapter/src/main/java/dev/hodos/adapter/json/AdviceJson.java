package dev.hodos.adapter.json;

import dev.hodos.core.advise.Recommendation;
import java.util.List;
import java.util.Optional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

public final class AdviceJson {

  private final JsonMapper mapper =
      JsonMapper.builder().enable(SerializationFeature.INDENT_OUTPUT).build();

  public String write(List<Recommendation> recommendations) {
    return mapper.writeValueAsString(new Report(recommendations)) + "\n";
  }

  public Optional<List<Recommendation>> read(String json) {
    try {
      return Optional.ofNullable(mapper.readValue(json, Report.class)).map(Report::recommendations);
    } catch (JacksonException _) {
      return Optional.empty();
    }
  }

  private record Report(List<Recommendation> recommendations) {}
}
