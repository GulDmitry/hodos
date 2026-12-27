package dev.hodos.cli.compose;

import dev.hodos.check.DriftGate;
import dev.hodos.check.Exemptions;
import dev.hodos.check.StampsGate;
import dev.hodos.core.change.Revision;
import dev.hodos.core.config.Gating;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.port.StampStore;
import dev.hodos.core.port.Symbols;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.SequencedMap;
import java.util.Set;
import java.util.function.Supplier;

public record ChangeGates(
    Optional<Revision> earlier,
    Symbols later,
    Gating gating,
    StampStore stamps,
    Exemptions exemptions) {

  public List<Gate> select(Set<String> ids) {
    SequencedMap<String, Supplier<Gate>> all = new LinkedHashMap<>();
    all.put("drift", () -> new DriftGate(earlier, later));
    all.put("stamps", () -> new StampsGate(stamps, exemptions));
    return all.entrySet().stream()
        .filter(entry -> ids.isEmpty() || ids.contains(entry.getKey()))
        .map(entry -> Gates.demoted(entry.getValue().get(), gating))
        .toList();
  }
}
