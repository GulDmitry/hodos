package dev.hodos.cli.compose;

import dev.hodos.adapter.appindex.AppIndexFolder;
import dev.hodos.adapter.filesystem.TreeFiles;
import dev.hodos.adapter.openspec.OpenSpecFormat;
import dev.hodos.adapter.org.ScipInputs;
import dev.hodos.adapter.profile.ProfileReader;
import dev.hodos.adapter.scip.ScipIndex;
import dev.hodos.adapter.targets.TextTargets;
import dev.hodos.check.AdvisoryGate;
import dev.hodos.check.AnchorsGate;
import dev.hodos.check.AppIndexGate;
import dev.hodos.check.ArchitectureDriftGate;
import dev.hodos.check.CommandsGate;
import dev.hodos.check.CorrespondenceGate;
import dev.hodos.check.EvidenceGate;
import dev.hodos.check.GeneratedGate;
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
import dev.hodos.core.org.render.Limits;
import dev.hodos.core.org.render.OrgPages;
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
    SequencedMap<String, String> gates = new LinkedHashMap<>();
    gates.put("links", "Every relative link and anchor resolves.");
    gates.put("structure", "No id is declared twice and the profile claims every structure.");
    gates.put("reachable", "Every document is reached by links from a root.");
    gates.put("size", "Pages, nodes and sentences stay within their budgets.");
    gates.put("lines", "No prose cites a line number.");
    gates.put("leaks", "No page names a term of the git-ignored leak terms file.");
    gates.put(
        "hidden",
        "No page or entry file hides an invisible character or an instructing comment; comments"
            + " advisory unless set gating.");
    gates.put(
        "agents",
        "The files an agent loads first hold to their tools' limits, imports and front matter, as"
            + " agnix reads them.");
    gates.put("references", "Every reference resolves to exactly one node.");
    gates.put("shape", "Requirements have scenarios, scenarios WHEN and THEN, specs a Purpose.");
    gates.put("duplicates", "No requirement is stated twice.");
    gates.put("index", "The index lists every capability once, with its spec's Purpose.");
    gates.put("terms", "Every marked term is defined, and one word has one meaning.");
    gates.put("supersession", "No superseded decision is cited.");
    gates.put("cycles", "No edge kind but links and mentions forms a cycle.");
    gates.put("markers", "No page holds an unresolved marker such as TBD.");
    gates.put("commands", "Every command target a page cites is declared by a build file.");
    gates.put("anchors", "Every requirement id the code names is declared by one node.");
    gates.put(
        "symbols", "Every code symbol a requirement names exists; every governs glob matches.");
    gates.put("states", "Every state a scenario names is declared and reachable.");
    gates.put("outcomes", "The same situation has one outcome.");
    gates.put(
        "operations",
        "Every operation of an API description is specified, and every named one exists.");
    gates.put("rules", "Every node holds to the SHACL shapes the configuration names.");
    gates.put("fields", "Every field a requirement names agrees with the schema and the entity.");
    gates.put(
        "removed", "No operation, message or field outlives the requirement a change removes.");
    gates.put("enums", "One concept has the same set of values in every layer holding it.");
    gates.put(
        "copy", "Every UI state a requirement names has its text in every configured locale.");
    gates.put(
        "app-index",
        "Every step and state of the stored app index exists,"
            + " and every card matches its requirement.");
    gates.put(
        "navigability",
        "A requirement is one link from the index, an index page within its fan-out, a link text"
            + " one file; advisory unless set gating.");
    gates.put(
        "drift",
        "A requirement and the code it names change together since `--since`; advisory unless set"
            + " gating.");
    gates.put("stamps", "No stamped link's specification end changed since it was stamped.");
    gates.put(
        "generated",
        "Every committed generated page equals the render of this tree and was not edited.");
    gates.put(
        "correspondence",
        "Every code container has a mount, every mount an owner, every instance a container.");
    gates.put(
        "architecture",
        "The model's relationships and the calls between containers agree; advisory unless set"
            + " gating.");
    gates.put(
        "layers",
        "No business requirement names an instance, environment, host or queue; advisory unless"
            + " set gating.");
    gates.put(
        "evidence",
        "No requirement is an unaccepted draft, and every fact a drafted one cites exists.");
    gates.put(
        "patterns", "A requirement statement follows an EARS pattern; advisory unless set gating.");
    return gates;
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
    all.put(
        "generated",
        () ->
            new GeneratedGate(
                new OrgPages(Limits.of(configuration), new OpenSpecFormat()),
                ScipIndex.references(
                    ScipInputs.of(
                        new TreeFiles(root).bytes(configuration.layers().globs(ScipIndex.ID)),
                        org.mounts())),
                org.out().orElse(DEFAULT_ORG_OUT)));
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
    return new AdvisoryGate(gate, "hidden".equals(gate.id()) ? HiddenGate::isComment : any -> true);
  }
}
