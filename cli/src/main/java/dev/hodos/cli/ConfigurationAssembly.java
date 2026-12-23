package dev.hodos.cli;

import dev.hodos.adapter.config.ConfigurationReader;
import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.filesystem.LeakTerms;
import dev.hodos.adapter.profile.ProfileReader;
import dev.hodos.adapter.profile.Profiles;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.port.SpecTree;
import java.nio.file.Path;
import java.util.List;

final class ConfigurationAssembly {

  private final Profiles profiles = new Profiles();
  private final ConfigurationReader configuration =
      new ConfigurationReader(profiles, List.copyOf(Gates.descriptions().sequencedKeySet()));

  Configuration configuration(Path root) {
    return configuration.read(root);
  }

  ProfileReader reader(Path root, Configuration read) {
    return profiles.reader(read.profile(), root);
  }

  SpecTree tree(Path root, ProfileReader reader) {
    return new DirectoryTree(root, reader);
  }

  Gates gates(Path root, Configuration read, ProfileReader reader) {
    return new Gates(read, new LeakTerms(root), reader.allowed());
  }
}
