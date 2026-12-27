package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class AdapterPackagesTest {

  private final Kinds kinds;

  AdapterPackagesTest(CodeBase codeBase) {
    kinds = new Kinds(codeBase);
  }

  @Test
  void whenAdapterPackageIsNamedByNoKindRowThenTheRuleFails() {
    assertThat(kinds.adapterPackagesNamedByNoRow()).isEmpty();
  }

  @Test
  void whenAdapterClassServesOneKindFromAnotherKindsPackageThenTheRuleFails() {
    assertThat(kinds.adapterClassesServingAnotherKindsPackage()).isEmpty();
  }
}
