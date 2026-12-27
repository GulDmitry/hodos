package dev.hodos.rules;

import static com.tngtech.archunit.lang.conditions.ArchConditions.be;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaField;
import com.tngtech.archunit.core.domain.JavaModifier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class CollaboratorsTest {

  private final JavaClasses classes;

  CollaboratorsTest(CodeBase codeBase) {
    classes = codeBase.classes();
  }

  @Test
  void noClassButValueRecordTakesMoreThanThreeCollaborators() {
    noClasses()
        .that()
        .areNotRecords()
        .and()
        .areNotEnums()
        .should(
            be(
                DescribedPredicate.describe(
                    "built from more than 3 collaborators",
                    (JavaClass type) ->
                        type.getConstructors().stream()
                            .anyMatch(
                                constructor -> constructor.getRawParameterTypes().size() > 3))))
        .check(classes);
  }

  @Test
  void noClassButValueRecordHoldsMoreThanThreeCollaboratorsOfTheCodeBase() {
    noClasses()
        .that()
        .areNotRecords()
        .and()
        .areNotEnums()
        .should(
            be(
                DescribedPredicate.describe(
                    "holding more than 3 fields typed by a class of the code base that is no value",
                    (JavaClass type) ->
                        type.getFields().stream()
                                .filter(
                                    field -> !field.getModifiers().contains(JavaModifier.STATIC))
                                .map(JavaField::getRawType)
                                .filter(held -> held.getPackageName().startsWith("dev.hodos"))
                                .filter(held -> !held.isRecord() && !held.isEnum())
                                .count()
                            > 3)))
        .check(classes);
  }
}
