package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClasses;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class WrappersTest {

  private final JavaClasses classes;
  private final JavaClasses mainClasses;

  WrappersTest(CodeBase codeBase) {
    classes = codeBase.classes();
    mainClasses = codeBase.mainClasses();
  }

  @Test
  void classWrappingAnInterfaceItImplementsDeclaresEveryDefaultMethodOfIt() {
    assertThat(new Wrappers().droppedDefaults(classes)).isEmpty();
  }

  @Test
  void whenClassWrapsSpecTreeThenItExtendsTheForwardingTree() {
    assertThat(new Wrappers().treesOutsideTheForwardingTree(classes)).isEmpty();
  }

  @Test
  void whenTreeChangesTheGraphItWrapsThenItsPagesComeFromThatGraph() {
    assertThat(new Wrappers().graphRewritersOutsideTheRewritingTree(mainClasses)).isEmpty();
  }
}
