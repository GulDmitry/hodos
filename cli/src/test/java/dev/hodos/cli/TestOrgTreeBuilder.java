package dev.hodos.cli;

import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.cli.compose.CacheAssembly;
import dev.hodos.cli.compose.ConfigurationAssembly;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.port.SpecTree;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Path;
import picocli.CommandLine;

final class TestOrgTreeBuilder {

  static final Path EXAMPLE = Path.of(System.getProperty("hodos.root"), "examples/org");

  private final Path directory;

  TestOrgTreeBuilder(Path directory) {
    this.directory = directory;
  }

  SpecTree tree() {
    ConfigurationAssembly assembly = new ConfigurationAssembly();
    Configuration configuration = assembly.configuration(directory);
    DirectoryTree files = assembly.tree(directory, assembly.reader(directory, configuration));
    return assembly.coded(
        directory,
        configuration,
        files,
        assembly.symbols(directory, configuration, CacheAssembly.off().declaredTypes()));
  }

  String check(String... gates) {
    String[] arguments = new String[gates.length + 2];
    arguments[0] = "check";
    System.arraycopy(gates, 0, arguments, 1, gates.length);
    arguments[arguments.length - 1] = directory.toString();
    StringWriter out = new StringWriter();
    CommandLine command = Hodos.commandLine().setOut(new PrintWriter(out));
    command.execute(arguments);
    return out.toString();
  }
}
