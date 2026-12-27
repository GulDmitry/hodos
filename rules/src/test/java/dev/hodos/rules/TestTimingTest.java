package dev.hodos.rules;

import static com.tngtech.archunit.core.domain.JavaCall.Predicates.target;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.assignableTo;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.belongToAnyOf;
import static com.tngtech.archunit.core.domain.properties.HasName.Predicates.nameMatching;
import static com.tngtech.archunit.core.domain.properties.HasOwner.Predicates.With.owner;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.lang.CompositeArchRule;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class TestTimingTest {

  private final JavaClasses tests;

  TestTimingTest(CodeBase codeBase) {
    tests = codeBase.testClasses();
  }

  @Test
  void noTestSleepsTimesOutOrStartsThreadOrExecutor() {
    CompositeArchRule.of(
            noClasses()
                .should()
                .callMethodWhere(
                    target(nameMatching("sleep|start|startVirtualThread"))
                        .and(target(owner(assignableTo("java.lang.Thread")))))
                .orShould()
                .callMethodWhere(
                    target(nameMatching("sleep")).and(target(owner(belongToAnyOf(TimeUnit.class)))))
                .orShould()
                .callMethodWhere(
                    target(nameMatching("assertTimeout.*"))
                        .and(target(owner(belongToAnyOf(Assertions.class)))))
                .orShould()
                .callMethodWhere(
                    target(nameMatching(".*Async"))
                        .and(target(owner(assignableTo(CompletableFuture.class)))))
                .orShould()
                .callMethodWhere(
                    target(nameMatching("wait")).and(target(owner(belongToAnyOf(Object.class)))))
                .orShould()
                .callMethodWhere(
                    target(nameMatching("park.*"))
                        .and(target(owner(assignableTo("java.util.concurrent.locks.LockSupport")))))
                .orShould()
                .callMethodWhere(target(nameMatching("parallel|parallelStream")))
                .orShould()
                .callConstructorWhere(
                    target(owner(assignableTo("java.lang.Thread")))
                        .or(target(owner(assignableTo("java.util.Timer")))))
                .orShould()
                .dependOnClassesThat(
                    assignableTo("java.util.concurrent.Executor")
                        .or(assignableTo("java.util.concurrent.Executors"))
                        .or(assignableTo("java.lang.Thread$Builder")))
                .orShould()
                .beAnnotatedWith(Timeout.class))
        .and(noMethods().should().beAnnotatedWith(Timeout.class))
        .check(tests);
  }
}
