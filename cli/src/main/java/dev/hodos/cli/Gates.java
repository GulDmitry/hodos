package dev.hodos.cli;

import dev.hodos.adapter.appindex.AppIndexFolder;
import dev.hodos.adapter.filesystem.EntryFiles;
import dev.hodos.adapter.filesystem.LeakTerms;
import dev.hodos.adapter.profile.ProfileReader;
import dev.hodos.adapter.targets.TextTargets;
import dev.hodos.check.AnchorsGate;
import dev.hodos.check.AppIndexGate;
import dev.hodos.check.CitedLinesGate;
import dev.hodos.check.CommandsGate;
import dev.hodos.check.CyclesGate;
import dev.hodos.check.DuplicatesGate;
import dev.hodos.check.HiddenGate;
import dev.hodos.check.IndexGate;
import dev.hodos.check.LeakGate;
import dev.hodos.check.LinksGate;
import dev.hodos.check.MarkersGate;
import dev.hodos.check.NavigabilityGate;
import dev.hodos.check.OutcomesGate;
import dev.hodos.check.ReachableGate;
import dev.hodos.check.ReferencesGate;
import dev.hodos.check.ShapeGate;
import dev.hodos.check.SiteRoutes;
import dev.hodos.check.SizeGate;
import dev.hodos.check.SmellsGate;
import dev.hodos.check.StatesGate;
import dev.hodos.check.StructureGate;
import dev.hodos.check.SupersessionGate;
import dev.hodos.check.SymbolsGate;
import dev.hodos.check.TermsGate;
import dev.hodos.core.appindex.AppIndexCompiler;
import dev.hodos.core.appindex.Effects;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.gate.Gate;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.SequencedMap;
import java.util.Set;
import java.util.function.Supplier;

final class Gates {

  private final Configuration configuration;
  private final ProfileReader reader;
  private final Path root;

  Gates(Configuration configuration, ProfileReader reader, Path root) {
    this.configuration = configuration;
    this.reader = reader;
    this.root = root;
  }

  static SequencedMap<String, String> descriptions() {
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
        "Every step and state of the stored app index exists, and every card matches its requirement.");
    gates.put(
        "navigability",
        "A requirement is one link from the index, an index page within its fan-out, a link text"
            + " one file; advisory unless set gating.");
    gates.put(
        "smells", "No requirement holds a vague word, an escape clause or an open list; advisory.");
    gates.put(
        "drift",
        "A requirement and the code it names change together since `--since`; advisory unless set"
            + " gating.");
    gates.put("stamps", "No stamped link's specification end changed since it was stamped.");
    return gates;
  }

  List<Gate> select(Set<String> ids) {
    SequencedMap<String, Supplier<Gate>> all = new LinkedHashMap<>();
    SiteRoutes routes =
        new SiteRoutes(configuration.reach().siteRoot(), configuration.reach().siteUrls());
    all.put("links", () -> new LinksGate(routes));
    all.put("structure", StructureGate::new);
    all.put("reachable", () -> new ReachableGate(configuration.reach().roots(), routes));
    all.put("size", () -> new SizeGate(configuration.budgets()));
    all.put("lines", CitedLinesGate::new);
    all.put(
        "leaks",
        () ->
            new LeakGate(
                configuration.disclosure().leakTerms(),
                new LeakTerms(root).read(configuration.disclosure().leakTerms())));
    all.put(
        "hidden",
        () ->
            new HiddenGate(
                configuration.disclosure().hidden(),
                new EntryFiles(root).read(configuration.disclosure().hidden().files())));
    all.put("agents", () -> AgentsAssembly.gate(root, configuration.disclosure().agents()));
    all.put("references", () -> new ReferencesGate(reader.allowed()));
    all.put("shape", ShapeGate::new);
    all.put("duplicates", DuplicatesGate::new);
    all.put("index", () -> new IndexGate(configuration.reach().index()));
    all.put("terms", TermsGate::new);
    all.put("supersession", SupersessionGate::new);
    all.put("cycles", CyclesGate::new);
    all.put("markers", () -> new MarkersGate(configuration.wording().markers()));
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
        configuration.layers().copy().locales());
    all.put(
        "app-index",
        () ->
            new AppIndexGate(
                new AppIndexFolder(root.resolve(configuration.appIndex().path())),
                new AppIndexCompiler(new Effects(configuration.appIndex())),
                configuration.appIndex().path() + "/" + AppIndexFolder.JSON));
    all.put("navigability", () -> new NavigabilityGate(configuration.reach()));
    all.put("smells", () -> new SmellsGate(configuration.wording().smells()));
    return all.entrySet().stream()
        .filter(entry -> ids.isEmpty() || ids.contains(entry.getKey()))
        .map(entry -> entry.getValue().get())
        .toList();
  }
}
