package dev.hodos.adapter.json;

import dev.hodos.core.change.Change;
import dev.hodos.core.graph.CanonicalId;
import java.util.List;
import org.jspecify.annotations.Nullable;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

public final class ChangesJson {

  private final JsonMapper mapper =
      JsonMapper.builder().enable(SerializationFeature.INDENT_OUTPUT).build();

  public String write(List<Change> changes) {
    return mapper.writeValueAsString(
            new Report(
                changes.stream()
                    .map(change ->
                        new Row(
                            change.kind().label(),
                            change.id().value(),
                            change.before().map(CanonicalId::value).orElse(null)))
                    .toList()))
        + "\n";
  }

  private record Report(List<Row> changes) {}

  private record Row(String kind, String id, @Nullable String before) {}
}
