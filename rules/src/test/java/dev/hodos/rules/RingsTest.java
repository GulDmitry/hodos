package dev.hodos.rules;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(SharedCodeBase.class)
class RingsTest {

  private final JavaClasses classes;

  RingsTest(CodeBase codeBase) {
    classes = codeBase.classes();
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "dev.hodos.core..",
        "dev.hodos.check..",
        "dev.hodos.nav..",
        "dev.hodos.advise..",
        "dev.hodos.proof.."
      })
  void aRingBelowTheAdaptersSeesOnlyTheCentreAndTheJdk(String ring) {
    classes()
        .that()
        .resideInAPackage(ring)
        .should()
        .onlyDependOnClassesThat()
        .resideInAnyPackage(
            ring,
            "dev.hodos.core..",
            "java..",
            "org.jspecify..",
            "org.junit..",
            "org.assertj..",
            "net.jqwik..")
        .check(classes);
  }

  @Test
  void onlyTheAdapterRingNamesFormatLibrary() {
    classes()
        .that()
        .resideInAPackage("dev.hodos.adapter..")
        .should()
        .onlyDependOnClassesThat()
        .resideInAnyPackage(
            "dev.hodos.adapter..",
            "dev.hodos.core..",
            "org.commonmark..",
            "com.google.re2j..",
            "com.networknt..",
            "org.jsoup..",
            "org.eclipse.jgit.ignore..",
            "org.eclipse.jgit.attributes..",
            "org.eclipse.jgit.lib..",
            "org.eclipse.jgit.revwalk..",
            "org.eclipse.jgit.storage.file..",
            "org.eclipse.jgit.treewalk..",
            "org.eclipse.jgit.api..",
            "org.eclipse.jgit.diff..",
            "org.eclipse.jgit.patch..",
            "org.eclipse.jgit.transport..",
            "org.eclipse.jetty..",
            "jakarta.servlet..",
            "com.github.javaparser..",
            "io.modelcontextprotocol..",
            "reactor.core..",
            "io.swagger.v3..",
            "org.apache.jena..",
            "net.sf.jsqlparser..",
            "com.google.protobuf..",
            "com.structurizr..",
            "org.treesitter..",
            "graphql..",
            "tools.jackson..",
            "com.fasterxml.jackson.annotation..",
            "java..",
            "javax.xml..",
            "org.w3c.dom..",
            "org.xml.sax..",
            "org.jspecify..",
            "org.junit..",
            "org.assertj..",
            "net.jqwik..")
        .check(classes);
  }

  @Test
  void theBuildToolsSeeNoRingAndNoRingSeesThem() {
    classes()
        .that()
        .resideInAPackage("dev.hodos.buildtools..")
        .should()
        .onlyDependOnClassesThat()
        .resideInAnyPackage(
            "dev.hodos.buildtools..",
            "java..",
            "javax.xml..",
            "org.w3c.dom..",
            "org.xml.sax..",
            "org.jspecify..",
            "org.junit..",
            "org.assertj..",
            "net.jqwik..")
        .check(classes);
    noClasses()
        .that()
        .resideOutsideOfPackage("dev.hodos.buildtools..")
        .should()
        .dependOnClassesThat()
        .resideInAPackage("dev.hodos.buildtools..")
        .check(classes);
  }

  @Test
  void theGradlePluginSeesNoRingAndNoRingSeesIt() {
    classes()
        .that()
        .resideInAPackage("dev.hodos.gradle..")
        .should()
        .onlyDependOnClassesThat()
        .resideInAnyPackage(
            "dev.hodos.gradle..",
            "org.gradle..",
            "javax.inject..",
            "java..",
            "org.jspecify..",
            "org.junit..",
            "org.assertj..",
            "net.jqwik..")
        .check(classes);
    noClasses()
        .that()
        .resideOutsideOfPackage("dev.hodos.gradle..")
        .should()
        .dependOnClassesThat()
        .resideInAPackage("dev.hodos.gradle..")
        .check(classes);
  }

  @Test
  void whenClassOfTheLoopIsReadThenItDependsOnNoRingAndNoRingDependsOnIt() {
    classes()
        .that()
        .resideInAPackage("dev.hodos.harness..")
        .should()
        .onlyDependOnClassesThat()
        .resideInAnyPackage(
            "dev.hodos.harness..",
            "picocli..",
            "tools.jackson..",
            "java..",
            "org.jspecify..",
            "org.junit..",
            "org.assertj..",
            "net.jqwik..")
        .check(classes);
    noClasses()
        .that()
        .resideOutsideOfPackage("dev.hodos.harness..")
        .should()
        .dependOnClassesThat()
        .resideInAPackage("dev.hodos.harness..")
        .check(classes);
  }

  @Test
  void whenClassOfARingIsReadThenItDependsOnNoRuleTest() {
    noClasses()
        .that()
        .resideOutsideOfPackage("dev.hodos.rules..")
        .should()
        .dependOnClassesThat()
        .resideInAPackage("dev.hodos.rules..")
        .check(classes);
  }

  @Test
  void whenModelPortIsReadThenItsTurnTypesLiveInItsPackage() {
    classes()
        .that()
        .haveFullyQualifiedName("dev.hodos.core.port.Model")
        .should(
            new ArchCondition<JavaClass>("have signature types in its own package") {
              @Override
              public void check(JavaClass port, ConditionEvents events) {
                for (JavaMethod method : port.getMethods()) {
                  Stream.concat(
                          Stream.of(method.getRawReturnType()),
                          method.getRawParameterTypes().stream())
                      .filter(type -> type.getPackageName().startsWith("dev.hodos.core"))
                      .filter(type -> !type.getPackageName().equals(port.getPackageName()))
                      .forEach(type ->
                          events.add(
                              SimpleConditionEvent.violated(
                                  method, method.getFullName() + " uses " + type.getName())));
                }
              }
            })
        .check(classes);
  }

  @Test
  void noRingAndNoPackageDependsOnItselfThroughAnother() {
    slices().matching("dev.hodos.(*)..").should().beFreeOfCycles().check(classes);
    slices().matching("dev.hodos.(**)").should().beFreeOfCycles().check(classes);
  }
}
