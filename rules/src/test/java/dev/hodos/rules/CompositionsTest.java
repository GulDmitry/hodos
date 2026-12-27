package dev.hodos.rules;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class CompositionsTest {

  private static final String PORTS = "dev.hodos.core.port";
  private static final String COMPOSE = "dev.hodos.cli.compose";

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
        .should(
            new ArchCondition<JavaClass>("implement no port outside " + COMPOSE) {
              @Override
              public void check(JavaClass type, ConditionEvents events) {
                boolean port =
                    type.getAllRawInterfaces().stream()
                        .anyMatch(each -> each.getPackageName().equals(PORTS));
                if (port && !type.getPackageName().equals(COMPOSE)) {
                  events.add(
                      SimpleConditionEvent.violated(
                          type, type.getName() + " implements a port outside " + COMPOSE));
                }
              }
            })
        .check(classes);
  }

  @Test
  void whenInterfaceIsImplementedInCliThenItLivesInCorePort() {
    classes()
        .that()
        .resideInAPackage("dev.hodos.cli..")
        .and()
        .areNotInterfaces()
        .should(
            new ArchCondition<JavaClass>("implement no interface of hodos outside " + PORTS) {
              @Override
              public void check(JavaClass type, ConditionEvents events) {
                type.getRawInterfaces().stream()
                    .filter(each -> each.getPackageName().startsWith("dev.hodos."))
                    .filter(each -> !each.getPackageName().equals(PORTS))
                    .filter(each -> !each.getPackageName().startsWith("dev.hodos.core.gate"))
                    .forEach(each ->
                        events.add(
                            SimpleConditionEvent.violated(
                                type, type.getName() + " implements " + each.getName())));
              }
            })
        .check(classes);
  }
}
