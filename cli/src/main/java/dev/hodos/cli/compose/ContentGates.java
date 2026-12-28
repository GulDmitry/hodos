package dev.hodos.cli.compose;

import dev.hodos.adapter.filesystem.EntryFiles;
import dev.hodos.adapter.filesystem.LeakTerms;
import dev.hodos.adapter.profile.ProfileReader;
import dev.hodos.adapter.targets.CitedExtensions;
import dev.hodos.check.CitedLinesGate;
import dev.hodos.check.CyclesGate;
import dev.hodos.check.DuplicatesGate;
import dev.hodos.check.HiddenGate;
import dev.hodos.check.IndexGate;
import dev.hodos.check.LeakGate;
import dev.hodos.check.LinksGate;
import dev.hodos.check.MarkersGate;
import dev.hodos.check.ReachableGate;
import dev.hodos.check.ReferencesGate;
import dev.hodos.check.ShapeGate;
import dev.hodos.check.SiteRoutes;
import dev.hodos.check.SizeGate;
import dev.hodos.check.StructureGate;
import dev.hodos.check.SupersessionGate;
import dev.hodos.check.TermsGate;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.gate.Gate;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class ContentGates {

  private ContentGates() {}

  public static void put(
      Map<String, Supplier<Gate>> all,
      Configuration configuration,
      ProfileReader reader,
      Path root,
      List<Path> programs) {
    SiteRoutes routes =
        new SiteRoutes(configuration.reach().siteRoot(), configuration.reach().siteUrls());
    all.put("links", () -> new LinksGate(routes));
    all.put("structure", StructureGate::new);
    all.put("reachable", () -> new ReachableGate(configuration.reach().roots(), routes));
    all.put("size", () -> new SizeGate(configuration.budgets()));
    all.put("lines", () -> new CitedLinesGate(CitedExtensions.all()));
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
    all.put(
        "agents", () -> AgentsAssembly.gate(root, configuration.disclosure().agents(), programs));
    all.put("references", () -> new ReferencesGate(reader.allowed()));
    all.put("shape", ShapeGate::new);
    all.put("duplicates", DuplicatesGate::new);
    all.put("index", () -> new IndexGate(configuration.reach().index()));
    all.put("terms", TermsGate::new);
    all.put("supersession", SupersessionGate::new);
    all.put("cycles", CyclesGate::new);
    all.put("markers", () -> new MarkersGate(configuration.wording().markers()));
  }
}
