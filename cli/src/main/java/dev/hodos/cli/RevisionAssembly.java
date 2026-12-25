package dev.hodos.cli;

import dev.hodos.adapter.profile.ProfileReader;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.port.SpecTree;
import java.nio.file.Path;

final class RevisionAssembly {

  private final ConfigurationAssembly assembly = new ConfigurationAssembly();

  SpecTree tree(Path folder) {
    Configuration configuration = assembly.configuration(folder);
    ProfileReader reader = assembly.reader(folder, configuration);
    return assembly.tree(folder, reader);
  }
}
