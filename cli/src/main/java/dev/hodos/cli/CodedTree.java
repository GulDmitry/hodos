package dev.hodos.cli;

import dev.hodos.cli.compose.CacheAssembly;
import dev.hodos.cli.compose.ConfigurationAssembly;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SpecTree;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Predicate;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.ParameterException;

final class CodedTree {

  private CodedTree() {}

  static void requireDirectory(CommandSpec spec, Path root) {
    if (!Files.isDirectory(root)) {
      throw new ParameterException(spec.commandLine(), "No directory to read: " + root);
    }
  }

  static SpecTree read(ConfigurationAssembly assembly, Path root, Configuration configuration) {
    return assembly.coded(
        root,
        configuration,
        assembly.tree(root, assembly.reader(root, configuration)),
        assembly.symbols(root, configuration, CacheAssembly.off().declaredTypes()));
  }

  static List<String> documents(SpecTree tree, Predicate<String> file) {
    return tree.graph().nodes().stream()
        .filter(node -> node.kind() == NodeKind.DOCUMENT)
        .map(Node::span)
        .map(Span::file)
        .filter(file)
        .toList();
  }
}
