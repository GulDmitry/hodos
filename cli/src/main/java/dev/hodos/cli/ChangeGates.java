package dev.hodos.cli;

import dev.hodos.check.DriftGate;
import dev.hodos.check.Exemptions;
import dev.hodos.check.StampsGate;
import dev.hodos.core.change.Revision;
import dev.hodos.core.config.Drift;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.port.StampStore;
import dev.hodos.core.port.Symbols;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.SequencedMap;
import java.util.Set;
import java.util.function.Supplier;

record ChangeGates(
    Optional<Revision> earlier,
    Symbols later,
    Drift drift,
    StampStore stamps,
    Exemptions exemptions) {

  List<Gate> select(Set<String> ids) {
    SequencedMap<String, Supplier<Gate>> all = new LinkedHashMap<>();
    all.put("drift", () -> new DriftGate(earlier, later, drift.gating()));
    all.put("stamps", () -> new StampsGate(stamps, exemptions));
    return all.entrySet().stream()
        .filter(entry -> ids.isEmpty() || ids.contains(entry.getKey()))
        .map(entry -> entry.getValue().get())
        .toList();
  }
}
