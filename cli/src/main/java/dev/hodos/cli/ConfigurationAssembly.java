package dev.hodos.cli;

import dev.hodos.adapter.config.ConfigurationReader;
import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.profile.Profiles;
import dev.hodos.core.port.SpecTree;
import java.nio.file.Path;

final class ConfigurationAssembly {

  private final Profiles profiles = new Profiles();
  private final ConfigurationReader configuration = new ConfigurationReader(profiles);

  SpecTree tree(Path root) {
    return new DirectoryTree(root, profiles.reader(configuration.read(root).profile()));
  }
}
