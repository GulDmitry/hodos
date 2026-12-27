package dev.hodos.rules;

import static com.tngtech.archunit.lang.conditions.ArchConditions.be;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.constructors;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaConstructor;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class ConstructorsTest {

  private final JavaClasses production;

  ConstructorsTest(CodeBase codeBase) {
    production = codeBase.mainClasses();
  }

  @Test
  void everyNonPrivateConstructorIsCalledFromProduction() {
    DescribedPredicate<JavaConstructor> reflected =
        DescribedPredicate.describe(
            "the one picocli, the ServiceLoader or Gradle calls by reflection",
            constructor ->
                constructor.getOwner().isAssignableTo("org.gradle.api.DefaultTask")
                    || (constructor.getRawParameterTypes().isEmpty()
                        && (constructor.getOwner().isAnnotatedWith("picocli.CommandLine$Command")
                            || Stream.of(
                                    "picocli.CommandLine$IVersionProvider",
                                    "dev.hodos.adapter.profile.hook.Hook",
                                    "org.gradle.api.Plugin",
                                    "org.pitest.mutationtest.build.MutationInterceptorFactory")
                                .anyMatch(constructor.getOwner()::isAssignableTo))));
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
                    (JavaConstructor constructor) ->
                        constructor.getAccessesToSelf().stream()
                            .anyMatch(
                                access -> production.contain(access.getOriginOwner().getName())))))
        .check(production);
  }
}
