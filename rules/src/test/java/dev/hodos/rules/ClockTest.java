package dev.hodos.rules;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import java.time.InstantSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class ClockTest {

  private final JavaClasses classes;

  ClockTest(CodeBase codeBase) {
    classes = codeBase.classes();
  }

  @Test
  void whenOneSecondClassOfTheCommandLineBuildsTheSystemClockThenTheRuleFails() {
    noClasses()
        .that()
        .resideInAPackage("dev.hodos.cli..")
        .and()
        .doNotHaveFullyQualifiedName("dev.hodos.cli.Hodos")
        .should()
        .callMethod(InstantSource.class, "system")
        .because("the one clock is built in Hodos and passed down")
        .check(classes);
  }
}
