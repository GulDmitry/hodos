package dev.hodos.cli.compose;

import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.java.DeclaredTypes;
import dev.hodos.adapter.java.JavaSymbols;
import dev.hodos.adapter.profile.ProfileReader;
import dev.hodos.core.change.Revision;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.port.SpecTree;
import java.nio.file.Path;

public final class RevisionAssembly {

  private final ConfigurationAssembly assembly = new ConfigurationAssembly();

  public Revision revision(Path folder, DeclaredTypes types) {
    Configuration configuration = assembly.configuration(folder);
    DirectoryTree files = assembly.tree(folder, assembly.reader(folder, configuration));
    JavaSymbols symbols = assembly.symbols(folder, configuration, types);
    return new Revision(assembly.coded(folder, configuration, files, symbols), symbols);
  }

  public SpecTree tree(Path folder) {
    Configuration configuration = assembly.configuration(folder);
    ProfileReader reader = assembly.reader(folder, configuration);
    return assembly.tree(folder, reader);
  }
}
