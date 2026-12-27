package dev.hodos.rules;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClasses;
import dev.hodos.core.finding.Finding;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class GatingTest {

  private final JavaClasses classes;
  private final TreeFiles files = new TreeFiles();
  private final CodeBase codeBase;

  GatingTest(CodeBase codeBase) {
    this.codeBase = codeBase;
    classes = codeBase.mainClasses();
  }

  @Test
  void whenClassOfCheckOtherThanAdvisoryGateDemotesFindingThenTheRuleFails() {
    noClasses()
        .that()
        .resideInAPackage("dev.hodos.check..")
        .and()
        .doNotHaveFullyQualifiedName("dev.hodos.check.AdvisoryGate")
        .and()
        .doNotHaveFullyQualifiedName("dev.hodos.check.ModelCheck")
        .and()
        .doNotHaveFullyQualifiedName("dev.hodos.check.CyclesGate")
        .should()
        .callMethod(Finding.class, "asAdvisory")
        .because(
            "AdvisoryGate demotes for every gate; ModelCheck keeps its precision floor and"
                + " CyclesGate demotes a cycle of containers, a fact of the finding and no setting")
        .check(classes);
  }

  @Test
  void whenTrackedConfigurationIsReadThenNoKeyOfGateHoldsGating() {
    List<String> tracked =
        files.under("cli/src/test/resources").stream()
            .filter(path -> path.endsWith("/hodos.yml"))
            .toList();

    assertThat(tracked).isNotEmpty();
    assertThat(tracked)
        .allSatisfy(path ->
            assertThat(codeBase.text(path))
                .doesNotContainPattern(
                    "(?m)^(drift|hidden|navigability|meaning|org):[^\\n]*\\bgating:"
                        + "|^(drift|hidden|navigability|meaning|org):[ \\t]*\\n"
                        + "(?:[ \\t]+[^\\n]*\\n)*?[ \\t]+gating:"));
    assertThat(codeBase.text("hodos.yml"))
        .doesNotContainPattern(
            "(?m)^(drift|hidden|navigability|meaning|org):[^\\n]*\\bgating:"
                + "|^(drift|hidden|navigability|meaning|org):[ \\t]*\\n"
                + "(?:[ \\t]+[^\\n]*\\n)*?[ \\t]+gating:");
  }
}
