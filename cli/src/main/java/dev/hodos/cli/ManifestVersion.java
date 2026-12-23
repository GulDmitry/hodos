package dev.hodos.cli;

import java.util.Optional;
import picocli.CommandLine.IVersionProvider;

final class ManifestVersion implements IVersionProvider {

  @Override
  public String[] getVersion() {
    return new String[] {
      Optional.ofNullable(ManifestVersion.class.getPackage().getImplementationVersion())
          .orElse("development")
    };
  }
}
