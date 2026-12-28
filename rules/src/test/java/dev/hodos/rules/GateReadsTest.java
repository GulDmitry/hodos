package dev.hodos.rules;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.port.SpecTree;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class GateReadsTest {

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
        .callMethod(SpecTree.class, "graph")
        .check(classes);
  }

  @Test
  void whenGateReadsTheWholeTreeThenItNamesItsReason() {
    noClasses()
        .that()
        .implement(Gate.class)
        .and()
        .doNotImplement("dev.hodos.core.gate.TreeGate")
        .and()
        .areNotInterfaces()
        .should()
        .callMethod(SpecTree.class, "graph")
        .check(classes);
  }
}
