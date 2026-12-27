package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.java.DeclaredTypes;
import dev.hodos.adapter.profile.ProfileReader;
import dev.hodos.adapter.sarif.FindingsSarif;
import dev.hodos.cli.compose.ConfigurationAssembly;
import dev.hodos.cli.compose.Gates;
import dev.hodos.core.cache.NoCache;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.PageGate;
import dev.hodos.core.port.SpecTree;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class PageGatesTest {

  private static final Set<String> PAGE_GATES =
      Set.of("size", "lines", "leaks", "markers", "commands");

  @TempDir private Path root;

  static Stream<Arguments> fixtures() throws IOException, URISyntaxException {
    return TestTreeBuilder.standFixtures()
        .filter(fixture -> PAGE_GATES.contains(String.valueOf(fixture.get()[0])));
  }

  @ParameterizedTest
  @MethodSource("fixtures")
  void whenPageGateRunsPageByPageThenItsFindingsEqualItsWholeTreeFindings(String id, String fixture)
      throws IOException, URISyntaxException {
    Path tree = new TestTreeBuilder(root).stand(fixture);
    ConfigurationAssembly assembly = new ConfigurationAssembly();
    Configuration configuration = assembly.configuration(tree);
    ProfileReader reader = assembly.reader(tree, configuration);
    SpecTree specs =
        assembly.coded(
            tree,
            configuration,
            assembly.tree(tree, reader),
            assembly.symbols(tree, configuration, new DeclaredTypes(new NoCache(), "test")));
    PageGate gate =
        (PageGate) new Gates(configuration, reader, tree).select(Set.of(id), List.of()).getFirst();

    List<Finding> pageByPage =
        specs.pages().stream().flatMap(path -> gate.run(specs, path).findings().stream()).toList();

    assertThat(sarif(pageByPage)).isEqualTo(sarif(gate.run(specs).findings()));
    assertThat(
            pageByPage.stream()
                .map(finding -> finding.printed() + "\n")
                .collect(Collectors.joining()))
        .isEqualTo(Files.readString(tree.resolve("expected.txt")));
  }

  private static String sarif(List<Finding> findings) {
    return new FindingsSarif("test", Gates.descriptions()).write(findings);
  }
}
