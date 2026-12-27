package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class TestCasesOnceTest {

  private final TestSyntax syntax;

  TestCasesOnceTest(CodeBase codeBase) {
    syntax = new TestSyntax(codeBase.sourceRoots());
  }

  @Test
  void twoTestMethodsOfOneFileEqualButForLayoutCommentsAndLocalNamesFailNamingBoth() {
    assertThat(
            new TestBodies(syntax)
                .bodies().stream()
                    .collect(
                        Collectors.groupingBy(
                            body -> body.place().replaceFirst("#.*", "") + body.text(),
                            Collectors.mapping(TestBodies.Body::place, Collectors.toList())))
                    .values())
        .as("the places of each test body")
        .isNotEmpty()
        .filteredOn(places -> places.size() > 1)
        .isEmpty();
  }

  @Test
  void parameterSourceHoldingOneRowTwiceFailsNamingTheTestAndTheRow() {
    assertThat(new TestData(syntax).rows())
        .as("the rows of each @CsvSource, @ValueSource and @MethodSource")
        .isNotEmpty()
        .doesNotHaveDuplicates();
  }
}
