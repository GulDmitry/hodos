package dev.hodos.adapter.json;

import dev.hodos.core.nav.Accuracy;
import dev.hodos.core.nav.Effort;
import dev.hodos.core.nav.Score;
import dev.hodos.core.nav.Totals;
import java.util.List;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

public final class NavReportJson {

  private final JsonMapper mapper =
      JsonMapper.builder().enable(SerializationFeature.INDENT_OUTPUT).build();

  public String write(List<Score> rows, Totals totals) {
    return mapper.writeValueAsString(
            new Report(
                rows.stream()
                    .map(row ->
                        new Row(
                            row.caseId(),
                            row.control(),
                            row.ending().label(),
                            row.accuracy(),
                            row.effort()))
                    .toList(),
                totals))
        + "\n";
  }

  private record Report(List<Row> cases, Totals totals) {}

  private record Row(String id, boolean control, String ending, Accuracy accuracy, Effort effort) {}
}
