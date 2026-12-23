package dev.hodos.rules;

import static com.tngtech.archunit.lang.conditions.ArchConditions.be;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.constructors;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaConstructor;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ConstructorsTest {

  private final JavaClasses production = new CodeBase().mainClasses();

  @Test
  void everyNonPrivateConstructorIsCalledFromProduction() {
    Set<String> awaitingCaller =
        Set.of(
            "dev.hodos.adapter.profile.FieldTables.<init>(dev.hodos.core.profile.Profile)",
            "dev.hodos.adapter.profile.FileSelectors.<init>(dev.hodos.core.profile.Profile)",
            "dev.hodos.adapter.profile.Manifest.<init>(dev.hodos.core.profile.Profile)",
            "dev.hodos.adapter.profile.NodeRules.<init>(dev.hodos.core.profile.Profile)",
            "dev.hodos.adapter.profile.ProfileLoader.<init>()",
            "dev.hodos.adapter.profile.RangeOwners.<init>()",
            "dev.hodos.core.graph.Resolver.<init>(dev.hodos.core.graph.ScopeGraph)",
            "dev.hodos.core.graph.ScopeGraph.<init>(java.util.Collection, java.util.Collection)");
    DescribedPredicate<JavaConstructor> pickedByPicocli =
        DescribedPredicate.describe(
            "the no-argument one picocli calls by reflection",
            constructor ->
                constructor.getRawParameterTypes().isEmpty()
                    && (constructor.getOwner().isAnnotatedWith("picocli.CommandLine$Command")
                        || constructor
                            .getOwner()
                            .isAssignableTo("picocli.CommandLine$IVersionProvider")));
    DescribedPredicate<JavaConstructor> builtBeforeCaller =
        DescribedPredicate.describe(
            "of a unit built before the profile engine ARCHITECTURE.md plans",
            constructor -> awaitingCaller.contains(constructor.getFullName()));

    constructors()
        .that()
        .areNotPrivate()
        .and()
        .areDeclaredInClassesThat()
        .areNotRecords()
        .and(DescribedPredicate.not(pickedByPicocli))
        .and(DescribedPredicate.not(builtBeforeCaller))
        .should(
            be(
                DescribedPredicate.describe(
                    "called from production",
                    (JavaConstructor constructor) -> !constructor.getAccessesToSelf().isEmpty())))
        .check(production);
    assertThat(
            production.stream()
                .flatMap(type -> type.getConstructors().stream())
                .filter(builtBeforeCaller))
        .as("each exempt constructor exists and production still never calls it")
        .hasSameSizeAs(awaitingCaller)
        .allSatisfy(constructor -> assertThat(constructor.getAccessesToSelf()).isEmpty());
  }
}
