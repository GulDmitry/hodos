package dev.hodos.cli;

import dev.hodos.adapter.profile.Profiles;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.index.IndexMeta;
import java.nio.file.Path;
import java.util.SortedMap;

final class IndexStamp {

  private IndexStamp() {}

  static IndexMeta of(
      Path root, Configuration configuration, String tool, SortedMap<String, String> hashes) {
    return IndexMeta.hashed(
        tool,
        configuration.profile() + "@" + new ManifestVersion().getVersion()[0],
        new Profiles().text(configuration.profile(), root),
        hashes);
  }
}
