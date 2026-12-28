package dev.hodos.adapter.json;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.advise.Review;
import dev.hodos.core.finding.Finding;
import java.util.List;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

public final class ReviewJson {

  private final JsonMapper mapper =
      JsonMapper.builder().enable(SerializationFeature.INDENT_OUTPUT).build();

  public String write(Review review) {
    return mapper.writeValueAsString(
            new Report(
                review.findings().stream()
                    .map(entry -> new Entry(entry.finding(), entry.recommendations()))
                    .toList(),
                review.others()))
        + "\n";
  }

  private record Report(List<Entry> findings, List<Recommendation> recommendations) {}

  private record Entry(@JsonUnwrapped Finding finding, List<Recommendation> recommendations) {}
}
