package dev.hodos.cli.compose;

import dev.hodos.check.CopyGate;
import dev.hodos.check.EnumsGate;
import dev.hodos.check.FieldsGate;
import dev.hodos.check.OperationsGate;
import dev.hodos.check.RemovedGate;
import dev.hodos.core.gate.Gate;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class LayerGates {

  private LayerGates() {}

  public static void put(
      Map<String, Supplier<Gate>> all, Supplier<Gate> rules, List<String> locales) {
    all.put("operations", OperationsGate::new);
    all.put("rules", rules);
    all.put("fields", FieldsGate::new);
    all.put("removed", RemovedGate::new);
    all.put("enums", EnumsGate::new);
    all.put("copy", () -> new CopyGate(locales));
  }
}
