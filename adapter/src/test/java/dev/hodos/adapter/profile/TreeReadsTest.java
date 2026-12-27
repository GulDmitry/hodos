package dev.hodos.adapter.profile;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.PageDeclarations;
import java.nio.file.Path;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TreeReadsTest {

  @TempDir private Path root;

  @Test
  void whenOnePageHoldsOneRequirementThenItsDeclarationsNameTheNodeId() {
    ProfileReader reader = new Profiles().reader("openspec", root);

    PageDeclarations declared =
        reader.declarations(
            "openspec/specs/links/spec.md",
            "# links Specification\n\n## Requirements\n\n### Requirement: Link\nIt SHALL.\n",
            reader.manifests(new TreeMap<>()));

    assertThat(declared.ids()).contains("links#requirement:link");
  }
}
