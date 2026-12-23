package dev.hodos.rules;

import static com.tngtech.archunit.lang.conditions.ArchConditions.be;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.constructors;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaConstructor;
import org.junit.jupiter.api.Test;

class ConstructorsTest {

  private final JavaClasses production = new CodeBase().mainClasses();

  @Test
  void everyNonPrivateConstructorIsCalledFromProduction() {
    DescribedPredicate<JavaConstructor> reflected =
        DescribedPredicate.describe(
            "the no-argument one picocli or the ServiceLoader calls by reflection",
            constructor ->
                constructor.getRawParameterTypes().isEmpty()
                    && (constructor.getOwner().isAnnotatedWith("picocli.CommandLine$Command")
                        || constructor
                            .getOwner()
                            .isAssignableTo("picocli.CommandLine$IVersionProvider")
                        || constructor
                            .getOwner()
                            .isAssignableTo("dev.hodos.adapter.profile.hook.Hook")));
    constructors()
        .that()
        .areNotPrivate()
        .and()
        .areDeclaredInClassesThat()
        .areNotRecords()
        .and(DescribedPredicate.not(reflected))
        .should(
            be(
                DescribedPredicate.describe(
                    "called from production",
                    (JavaConstructor constructor) -> !constructor.getAccessesToSelf().isEmpty())))
        .check(production);
  }
}
