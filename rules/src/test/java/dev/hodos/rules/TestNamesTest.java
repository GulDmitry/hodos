package dev.hodos.rules;

import static com.tngtech.archunit.lang.conditions.ArchConditions.be;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class TestNamesTest {

  private final CodeBase codeBase;
  private final JavaClasses production;

  TestNamesTest(CodeBase codeBase) {
    this.codeBase = codeBase;
    production = codeBase.mainClasses();
  }

  @Test
  void everyUnitTestIsNamedAfterMainClassOfItsPackage() {
    classes()
        .that()
        .areTopLevelClasses()
        .and()
        .resideOutsideOfPackage("dev.hodos.rules")
        .and(
            DescribedPredicate.describe(
                "are no builder, fake or scanner",
                (JavaClass type) -> !codeBase.isSharedByTests(type)))
        .should(
            be(
                DescribedPredicate.describe(
                    "named <MainClass>Test after a main class of its package",
                    (JavaClass type) ->
                        type.getSimpleName().endsWith("Test")
                            && production.contain(type.getName().replaceFirst("Test$", "")))))
        .check(codeBase.testClasses());
  }
}
