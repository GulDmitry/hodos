package dev.hodos.rules;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import com.tngtech.archunit.core.domain.JavaClasses;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class CompositionsTest {

  private final String ports = "dev.hodos.core.port";
  private final String compose = "dev.hodos.cli.compose";
  private final JavaClasses classes;

  CompositionsTest(CodeBase codeBase) {
    classes = codeBase.classes();
  }

  @Test
  void whenClassOfCliImplementsPortThenItLivesInCompose() {
    classes()
        .that()
        .resideInAPackage("dev.hodos.cli..")
        .and()
        .areNotInterfaces()
        .should(Conditions.implementsNoPortOutside(ports, compose))
        .check(classes);
  }

  @Test
  void whenInterfaceIsImplementedInCliThenItLivesInCorePort() {
    classes()
        .that()
        .resideInAPackage("dev.hodos.cli..")
        .and()
        .areNotInterfaces()
        .should(Conditions.implementsNoInterfaceOfHodosOutside(ports))
        .check(classes);
  }
}
