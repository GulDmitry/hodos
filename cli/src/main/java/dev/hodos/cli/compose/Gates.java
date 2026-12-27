package dev.hodos.cli.compose;

import dev.hodos.adapter.appindex.AppIndexFolder;
import dev.hodos.adapter.profile.ProfileReader;
import dev.hodos.adapter.targets.TextTargets;
import dev.hodos.check.AdvisoryGate;
import dev.hodos.check.AnchorsGate;
import dev.hodos.check.AppIndexGate;
import dev.hodos.check.ArchitectureDriftGate;
import dev.hodos.check.CommandsGate;
import dev.hodos.check.CorrespondenceGate;
import dev.hodos.check.EvidenceGate;
import dev.hodos.check.HiddenGate;
import dev.hodos.check.LayerSeparationGate;
import dev.hodos.check.NavigabilityGate;
import dev.hodos.check.OutcomesGate;
import dev.hodos.check.PatternsGate;
import dev.hodos.check.StatesGate;
import dev.hodos.check.SymbolsGate;
import dev.hodos.core.appindex.AppIndexCompiler;
import dev.hodos.core.appindex.Effects;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.Gating;
import dev.hodos.core.config.OrgSettings;
import dev.hodos.core.gate.Gate;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.SequencedMap;
import java.util.Set;
import java.util.function.Supplier;

public final class Gates {

  public static final String DEFAULT_ORG_OUT = "organization";

  private final Configuration configuration;
  private final ProfileReader reader;
  private final Path root;

  public Gates(Configuration configuration, ProfileReader reader, Path root) {
    this.configuration = configuration;
    this.reader = reader;
    this.root = root;
  }

  public static SequencedMap<String, String> descriptions() {
    return GateDescriptions.all();
  }

  public static SequencedMap<String, String> descriptions(List<Gate> gates) {
    return GateDescriptions.listed(gates);
  }

  public List<Gate> select(Set<String> ids, List<Path> programs) {
    SequencedMap<String, Supplier<Gate>> all = new LinkedHashMap<>();
    ContentGates.put(all, configuration, reader, root, programs);
    all.put(
        "commands",
        () -> new CommandsGate(new TextTargets(root, configuration.commands().known())));
    all.put("anchors", () -> new AnchorsGate(!reader.codeMentions().isEmpty()));
    all.put("symbols", SymbolsGate::new);
    all.put("states", StatesGate::new);
    all.put("outcomes", OutcomesGate::new);
    LayerGates.put(
        all,
        () -> RulesAssembly.gate(root, configuration.layers().rules()),
        configuration.layers().locales());
    all.put(
        "app-index",
        () ->
            new AppIndexGate(
                new AppIndexFolder(root.resolve(configuration.appIndex().path())),
                new AppIndexCompiler(
                    new Effects(
                        configuration.appIndex().outward(),
                        configuration.appIndex().irreversible())),
                configuration.appIndex().path() + "/" + AppIndexFolder.JSON));
    all.put("navigability", () -> new NavigabilityGate(configuration.reach()));
    OrgSettings org = configuration.org();
    all.put("generated", () -> GeneratedGates.of(root, configuration));
    all.put("correspondence", () -> new CorrespondenceGate(org.contexts()));
    all.put("architecture", () -> new ArchitectureDriftGate());
    all.put("layers", () -> new LayerSeparationGate());
    all.put("evidence", EvidenceGate::new);
    all.put("patterns", () -> new PatternsGate());
    return all.entrySet().stream()
        .filter(entry -> ids.isEmpty() || ids.contains(entry.getKey()))
        .map(entry -> demoted(entry.getValue().get(), configuration.gating()))
        .toList();
  }

  public static Gate demoted(Gate gate, Gating gating) {
    if (!Gating.advisory().contains(gate.id()) || gating.sets(gate.id())) {
      return gate;
    }
    return new AdvisoryGate(gate, "hidden".equals(gate.id()) ? HiddenGate::isComment : _ -> true);
  }
}
