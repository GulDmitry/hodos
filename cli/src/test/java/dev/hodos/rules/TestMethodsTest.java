package dev.hodos.rules;

import static com.tngtech.archunit.lang.conditions.ArchConditions.be;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaModifier;
import net.jqwik.api.Example;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;

@ExtendWith(SharedCodeBase.class)
class TestMethodsTest {

  private final CodeBase codeBase;

  TestMethodsTest(CodeBase codeBase) {
    this.codeBase = codeBase;
  }

  @Test
  void everyMethodOfTestClassIsTestOrBelongsToBuilderFakeOrScanner() {
    DescribedPredicate<JavaMethod> writtenForRecord =
        DescribedPredicate.describe(
            "written by javac for a record",
            method ->
                method.getOwner().isRecord()
                    && (method.getName().matches("equals|hashCode|toString")
                        || method.getOwner().tryGetField(method.getName()).isPresent()));
    DescribedPredicate<JavaMethod> writtenForEnum =
        DescribedPredicate.describe(
            "written by javac for an enum",
            method -> method.getOwner().isEnum() && method.getName().matches("values|valueOf"));

    methods()
        .that()
        .doNotHaveModifier(JavaModifier.SYNTHETIC)
        .and(DescribedPredicate.not(writtenForRecord.or(writtenForEnum)))
        .and()
        .areDeclaredInClassesThat(
            DescribedPredicate.describe(
                "are no builder, fake or scanner",
                (JavaClass type) -> !codeBase.isSharedByTests(type)))
        .should()
        .beAnnotatedWith(Test.class)
        .orShould()
        .beAnnotatedWith(ParameterizedTest.class)
        .orShould()
        .beAnnotatedWith(RepeatedTest.class)
        .orShould()
        .beAnnotatedWith(TestFactory.class)
        .orShould()
        .beAnnotatedWith(Property.class)
        .orShould()
        .beAnnotatedWith(Example.class)
        .orShould()
        .beAnnotatedWith(Provide.class)
        .orShould()
        .beAnnotatedWith(BeforeEach.class)
        .orShould()
        .beAnnotatedWith(AfterEach.class)
        .check(codeBase.testClasses());
  }

  @Test
  void testClassHoldsNoStaticFieldOutsideBuilderFakeOrScanner() {
    noFields()
        .that()
        .doNotHaveModifier(JavaModifier.SYNTHETIC)
        .and()
        .areDeclaredInClassesThat(
            DescribedPredicate.describe(
                "are no builder, fake or scanner",
                (JavaClass type) -> !codeBase.isSharedByTests(type)))
        .should()
        .beStatic()
        .check(codeBase.testClasses());
  }

  @Test
  void everyPropertyAssertsOrReturnsItsLawAsBoolean() {
    methods()
        .that()
        .areAnnotatedWith(Property.class)
        .or()
        .areAnnotatedWith(Example.class)
        .should(
            be(
                DescribedPredicate.describe(
                    "returning boolean or calling an assertion",
                    (JavaMethod method) ->
                        method.getRawReturnType().isEquivalentTo(boolean.class)
                            || method.getMethodCallsFromSelf().stream()
                                .anyMatch(call ->
                                    call.getTargetOwner().getPackageName().startsWith("org.assertj")
                                        || call.getName().matches("assert.*|fail")))))
        .allowEmptyShould(true)
        .check(codeBase.testClasses());
  }
}
