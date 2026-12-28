package dev.hodos.core.nav;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import org.junit.jupiter.api.Test;

class OrgRowTest {

  @Test
  void itemRowIsInTheSectionBeforeItsHashAndSectionRowIsInItself() {
    assertThat(new OrgRow("billing#late", RowClass.AS_IS, Set.of()).section()).isEqualTo("billing");
    assertThat(new OrgRow("billing", RowClass.AS_IS, Set.of()).section()).isEqualTo("billing");
    assertThat(new OrgRow("#late", RowClass.AS_IS, Set.of()).section()).isEmpty();
  }

  @Test
  void rowClassIsNamedInLowerCaseWithHyphens() {
    assertThat(RowClass.TO_BE.label()).isEqualTo("to-be");
  }
}
