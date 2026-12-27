package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class KindsTableTest {

  private final Kinds kinds;

  KindsTableTest(CodeBase codeBase) {
    kinds = new Kinds(codeBase);
  }

  @Test
  void whenGateIsNotNamedInTheGateRowThenTheRuleFails() {
    assertThat(kinds.gatesNotNamedInGateRow()).isEmpty();
  }

  @Test
  void whenRowNamesClassOrFolderThatDoesNotExistThenTheRuleFails() {
    assertThat(kinds.namesNoClassOrFolder()).isEmpty();
  }

  @Test
  void whenPackageImplementsKindOutsideItsRowThenTheRuleFails() {
    assertThat(kinds.implementationsOutsideTheirRow()).isEmpty();
  }
}
