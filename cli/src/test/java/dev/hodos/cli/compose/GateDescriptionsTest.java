package dev.hodos.cli.compose;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.profile.ProfileReader;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.TreeGate;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GateDescriptionsTest {

  @TempDir private Path root;

  @Test
  void whenTheGatesAreListedThenWholeTreeGateShowsItsReason() {
    ConfigurationAssembly assembly = new ConfigurationAssembly();
    Configuration configuration = assembly.configuration(root);
    ProfileReader reader = assembly.reader(root, configuration);
    List<Gate> gates = new Gates(configuration, reader, root).select(Set.of(), List.of());

    var listed = Gates.descriptions(gates);

    assertThat(gates).filteredOn(TreeGate.class::isInstance).isNotEmpty();
    assertThat(gates)
        .filteredOn(TreeGate.class::isInstance)
        .map(TreeGate.class::cast)
        .allSatisfy(gate -> {
          assertThat(gate.reason()).isNotBlank();
          assertThat(listed.get(gate.id())).contains(gate.reason());
        });
    assertThat(listed.get("size")).isEqualTo(Gates.descriptions().get("size"));
  }
}
