package dev.hodos.rules;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class ProcessesTest {

  private final ArchRule ONLY_PROGRAM_STARTS_PROCESSES =
      noClasses()
          .that()
          .doNotHaveFullyQualifiedName("dev.hodos.adapter.process.Program")
          .should()
          .dependOnClassesThat()
          .haveNameMatching("java\\.lang\\.Process(Builder)?(\\$.*)?");

  private final JavaClasses classes;

  ProcessesTest(CodeBase codeBase) {
    classes = codeBase.classes();
  }

  @Test
  void whenEveryClassOfARingAndEverySourceSetIsReadThenOnlyProgramStartsAProcess() {
    ONLY_PROGRAM_STARTS_PROCESSES.check(classes.that(not(resideInAPackage("dev.hodos.harness.."))));
  }

  @Test
  void whenClassOtherThanProgramStartsProcessThenTheRuleFails() {
    assertThatThrownBy(() ->
            ONLY_PROGRAM_STARTS_PROCESSES.check(
                classes.that(resideInAPackage("dev.hodos.harness.host"))))
        .isInstanceOf(AssertionError.class)
        .hasMessageContaining("java.lang.Process");
  }
}
