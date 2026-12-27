package dev.hodos.adapter.nav;

import dev.hodos.core.nav.Accuracy;
import dev.hodos.core.nav.Effort;
import dev.hodos.core.nav.Score;
import dev.hodos.core.nav.Totals;
import dev.hodos.core.port.Usage;
import java.util.List;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

public final class NavReportJson {

  private final JsonMapper mapper =
      JsonMapper.builder().enable(SerializationFeature.INDENT_OUTPUT).build();

  public String write(List<Score> rows, Totals totals) {
    return mapper.writeValueAsString(new Report(cases(rows), totals)) + "\n";
  }

  public String write(List<Score> rows, Totals totals, Usage usage) {
    return mapper.writeValueAsString(new BilledReport(cases(rows), totals, usage)) + "\n";
  }

  private static List<Row> cases(List<Score> rows) {
    return rows.stream()
        .map(row ->
            new Row(
                row.caseId(), row.control(), row.ending().label(), row.accuracy(), row.effort()))
        .toList();
  }

  private record Report(List<Row> cases, Totals totals) {}

  private record BilledReport(List<Row> cases, Totals totals, Usage usage) {}

  private record Row(String id, boolean control, String ending, Accuracy accuracy, Effort effort) {}
}
