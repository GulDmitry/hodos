package dev.hodos.rules;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class GateReadsTest {

  private static final String GATE = "dev.hodos.core.gate.Gate";
  private static final String SPEC_TREE = "dev.hodos.core.port.SpecTree";

  private final JavaClasses classes;

  GateReadsTest(CodeBase codeBase) {
    classes = codeBase.mainClasses();
  }

  @Test
  void whenClassIsPageGateThenItNeverCallsTheWholeGraph() {
    noClasses()
        .that()
        .implement("dev.hodos.core.gate.PageGate")
        .should()
        .callMethod(SPEC_TREE, "graph")
        .check(classes);
  }

  @Test
  void whenGateReadsTheWholeTreeThenItNamesItsReason() {
    noClasses()
        .that()
        .implement(GATE)
        .and()
        .doNotImplement("dev.hodos.core.gate.TreeGate")
        .and()
        .areNotInterfaces()
        .should()
        .callMethod(SPEC_TREE, "graph")
        .check(classes);
  }
}
