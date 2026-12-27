package dev.hodos.rules;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import com.tngtech.archunit.core.domain.JavaClasses;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class CompositionsTest {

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
        .should(Conditions.implementsNoPortOutside("dev.hodos.core.port", "dev.hodos.cli.compose"))
        .check(classes);
  }

  @Test
  void whenInterfaceIsImplementedInCliThenItLivesInCorePort() {
    classes()
        .that()
        .resideInAPackage("dev.hodos.cli..")
        .and()
        .areNotInterfaces()
        .should(Conditions.implementsNoInterfaceOfHodosOutside("dev.hodos.core.port"))
        .check(classes);
  }
}
