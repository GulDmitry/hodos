package dev.hodos.cli.compose;

import dev.hodos.adapter.filesystem.TreeFiles;
import dev.hodos.adapter.openspec.OpenSpecFormat;
import dev.hodos.adapter.org.ScipInputs;
import dev.hodos.adapter.scip.ScipIndex;
import dev.hodos.check.GeneratedGate;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.org.render.Limits;
import dev.hodos.core.org.render.OrgPages;
import java.nio.file.Path;

final class GeneratedGates {

  private GeneratedGates() {}

  static GeneratedGate of(Path root, Configuration configuration) {
    return new GeneratedGate(
        new OrgPages(Limits.of(configuration), new OpenSpecFormat()),
        ScipIndex.references(
            ScipInputs.of(
                new TreeFiles(root).bytes(configuration.layers().globs(ScipIndex.ID)),
                configuration.org().mounts())),
        configuration.org().out().orElse(Gates.DEFAULT_ORG_OUT));
  }
}
