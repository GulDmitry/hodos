package dev.hodos.adapter.openspec;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.port.SpecFormat.Requirement;
import dev.hodos.core.port.SpecFormat.Scenario;
import java.util.List;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.AlphaChars;
import net.jqwik.api.constraints.NotBlank;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Test;

class OpenSpecFormatTest {

  private final OpenSpecFormat format = new OpenSpecFormat();

  @Property
  void whenRequirementIsWrittenThenReadingThePageGivesItBack(
      @ForAll @AlphaChars @NotBlank @StringLength(max = 30) String name,
      @ForAll @AlphaChars @NotBlank @StringLength(max = 30) String statement,
      @ForAll @AlphaChars @NotBlank @StringLength(max = 30) String scenario) {
    String page =
        "# Title\n\nintro\n\n"
            + format.requirement(name, statement, List.of(new Scenario(scenario, "a", "b")))
            + "\n"
            + format.requirement("Second", "text", List.of());

    List<Requirement> read = format.requirements(page);

    assertThat(read).extracting(Requirement::name).containsExactly(name, "Second");
    assertThat(read.getFirst().body())
        .startsWith(statement)
        .contains("#### Scenario: " + scenario, "- **WHEN** a", "- **THEN** b");
    assertThat(read.getFirst().line()).isEqualTo(4);
  }

  @Test
  void whenPageHoldsNoRequirementHeadingThenNoRequirementIsRead() {
    assertThat(format.requirements("# Title\n\n## Requirements\n\n#### Scenario: x\n")).isEmpty();
  }
}
