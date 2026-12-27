package dev.hodos.cli.compose;

import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.profile.ProfileReader;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.port.DraftJudge;
import dev.hodos.core.port.SpecTree;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Runs the real gates that judge a draft over the tree with the draft page in place of the file on
 * disk, and keeps the findings that name the page.
 */
public final class DraftChecks implements DraftJudge {

  private final Path root;
  private final Configuration configuration;
  private final String page;

  public DraftChecks(Path root, Configuration configuration, String page) {
    this.root = root;
    this.configuration = configuration;
    this.page = page;
  }

  @Override
  public List<Finding> judge(String text) {
    ConfigurationAssembly assembly = new ConfigurationAssembly();
    ProfileReader reader = assembly.reader(root, configuration);
    DirectoryTree files = new DirectoryTree(root, reader, Map.of(page, text));
    SpecTree tree =
        assembly.coded(
            root,
            configuration,
            files,
            assembly.symbols(root, configuration, CacheAssembly.off().declaredTypes()));
    List<Gate> gates =
        assembly
            .gates(root, configuration, reader)
            .select(Set.of("evidence", "shape", "size", "duplicates"), List.of());
    return gates.stream()
        .flatMap(gate -> gate.run(tree).findings().stream())
        .filter(finding -> finding.path().equals(page))
        .toList();
  }
}
