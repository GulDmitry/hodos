package dev.hodos.adapter.json;

import dev.hodos.core.gate.GateResult;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

public final class GateResultsJson {

  private final JsonMapper mapper = JsonMapper.builder().build();

  public String write(Map<String, GateResult> results, SortedMap<String, Boolean> asked) {
    return mapper.writeValueAsString(new Kept(results, asked));
  }

  public Optional<Kept> read(String json) {
    try {
      return Optional.ofNullable(mapper.readValue(json, Kept.class));
    } catch (JacksonException _) {
      return Optional.empty();
    }
  }

  public record Kept(Map<String, GateResult> results, SortedMap<String, Boolean> asked) {

    public Kept {
      results = Collections.unmodifiableMap(new LinkedHashMap<>(results));
      asked = Collections.unmodifiableSortedMap(new TreeMap<>(asked));
    }
  }
}
