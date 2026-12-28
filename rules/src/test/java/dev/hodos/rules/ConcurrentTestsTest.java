package dev.hodos.rules;

import static com.tngtech.archunit.core.domain.JavaCall.Predicates.target;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.assignableTo;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.belongToAnyOf;
import static com.tngtech.archunit.core.domain.properties.HasName.Predicates.nameMatching;
import static com.tngtech.archunit.core.domain.properties.HasOwner.Predicates.With.owner;
import static com.tngtech.archunit.lang.conditions.ArchConditions.be;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaAnnotation;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.lang.CompositeArchRule;
import java.io.File;
import java.nio.file.Files;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.Isolated;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.ResourceLocks;

@ExtendWith(SharedCodeBase.class)
class ConcurrentTestsTest {

  private final CodeBase codeBase;
  private final JavaClasses tests;

  ConcurrentTestsTest(CodeBase codeBase) {
    this.codeBase = codeBase;
    tests = codeBase.testClasses();
  }

  @Test
  void everyModuleRunsTestMethodsAndClassesConcurrently() {
    assertThat(codeBase.sourceRoots())
        .filteredOn(sourceRoot -> !sourceRoot.endsWith("/src/main/java"))
        .isNotEmpty()
        .allSatisfy(sourceRoot ->
            assertThat(
                    codeBase
                        .text(
                            sourceRoot.replaceFirst("java$", "resources/junit-platform.properties"))
                        .lines())
                .as(sourceRoot)
                .contains(
                    "junit.jupiter.execution.parallel.enabled = true",
                    "junit.jupiter.execution.parallel.mode.default = concurrent",
                    "junit.jupiter.execution.parallel.mode.classes.default = concurrent"));
  }

  @Test
  void noTestClassOptsOutOfConcurrency() {
    DescribedPredicate<JavaAnnotation<?>> sameThread =
        DescribedPredicate.describe(
            "@Execution(SAME_THREAD)",
            annotation ->
                annotation.getRawType().isEquivalentTo(Execution.class)
                    && String.valueOf(annotation.get("value").orElse("")).endsWith("SAME_THREAD"));

    CompositeArchRule.of(
            noClasses()
                .should()
                .beMetaAnnotatedWith(ResourceLock.class)
                .orShould()
                .beMetaAnnotatedWith(ResourceLocks.class)
                .orShould()
                .beMetaAnnotatedWith(Isolated.class)
                .orShould()
                .beMetaAnnotatedWith(TestInstance.class)
                .orShould()
                .beMetaAnnotatedWith(TestMethodOrder.class)
                .orShould()
                .beMetaAnnotatedWith(sameThread))
        .and(
            noMethods()
                .should()
                .beMetaAnnotatedWith(ResourceLock.class)
                .orShould()
                .beMetaAnnotatedWith(ResourceLocks.class)
                .orShould()
                .beMetaAnnotatedWith(BeforeAll.class)
                .orShould()
                .beMetaAnnotatedWith(sameThread))
        .check(tests);
  }

  @Test
  void everyRuleTestTakesTheOneCodeBaseOfTheRun() {
    noClasses().should().callConstructor(CodeBase.class).check(tests);
  }

  @Test
  void everyFileTestWritesIsUnderTempDir() {
    String writer =
        "java\\.nio\\.file\\.Files\\.(write|writeString|newOutputStream|newBufferedWriter"
            + "|newByteChannel|create(File|Directory|Directories|Link|SymbolicLink)|copy|move"
            + "|delete|deleteIfExists|set(Attribute|LastModifiedTime|Owner"
            + "|PosixFilePermissions))\\(.*"
            + "|java\\.io\\.File\\.(mkdirs?|createNewFile|delete|renameTo|set(Writable|Readable"
            + "|Executable|LastModified))\\(.*"
            + "|java\\.io\\.(FileOutputStream|FileWriter|RandomAccessFile)\\.<init>\\(.*"
            + "|java\\.io\\.Print(Writer|Stream)\\.<init>\\(java\\.(lang\\.String|io\\.File)[,)].*";
    DescribedPredicate<JavaClass> writesFile =
        DescribedPredicate.describe(
            "write a file, by a call or a reference, and are no builder, fake or scanner",
            type ->
                !codeBase.isSharedByTests(type)
                    && type.getAccessesFromSelf().stream()
                        .anyMatch(access -> access.getTarget().getFullName().matches(writer)));

    CompositeArchRule.of(
            classes()
                .that(writesFile)
                .should(
                    be(
                        DescribedPredicate.describe(
                            "a class declaring a @TempDir",
                            (JavaClass type) ->
                                type.getFields().stream()
                                        .anyMatch(field -> field.isAnnotatedWith(TempDir.class))
                                    || type.getCodeUnits().stream()
                                        .flatMap(codeUnit -> codeUnit.getParameters().stream())
                                        .anyMatch(parameter ->
                                            parameter.isAnnotatedWith(TempDir.class)))))
                .allowEmptyShould(true))
        .and(
            noClasses()
                .that(
                    DescribedPredicate.describe(
                        "are no builder, fake or scanner", type -> !codeBase.isSharedByTests(type)))
                .should()
                .callMethodWhere(
                    target(nameMatching("createTemp(File|Directory)"))
                        .and(target(owner(belongToAnyOf(Files.class))))
                        .or(
                            target(nameMatching("createTempFile"))
                                .and(target(owner(assignableTo(File.class)))))))
        .check(tests);
  }
}
