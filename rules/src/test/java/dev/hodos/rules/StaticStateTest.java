package dev.hodos.rules;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.assignableTo;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaModifier;
import java.util.Collection;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class StaticStateTest {

  private final JavaClasses classes;

  StaticStateTest(CodeBase codeBase) {
    classes = codeBase.classes();
  }

  @Test
  void everyStaticFieldIsFinal() {
    fields()
        .that()
        .areStatic()
        .and()
        .doNotHaveModifier(JavaModifier.SYNTHETIC)
        .should()
        .beFinal()
        .allowEmptyShould(true)
        .check(classes);
  }

  @Test
  void noStaticFieldHoldsCollectionOrArray() {
    noFields()
        .that()
        .areStatic()
        .and()
        .doNotHaveModifier(JavaModifier.SYNTHETIC)
        .should()
        .haveRawType(assignableTo(Collection.class).or(assignableTo(Map.class)))
        .orShould()
        .haveRawType(DescribedPredicate.describe("an array", JavaClass::isArray))
        .allowEmptyShould(true)
        .check(classes);
  }
}
