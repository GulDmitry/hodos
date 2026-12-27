package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class TestDataBudgetTest {

  private final Map<String, Integer> budgets = Map.of("elements", 5, "rows", 11, "lines", 16);
  private final List<TestData.Literal> literals;
  private final List<String> overBudget;
  private final List<String[]> register;

  TestDataBudgetTest(CodeBase codeBase) {
    literals = new TestData(new TestSyntax(codeBase.sourceRoots())).literals();
    overBudget =
        literals.stream()
            .filter(literal -> literal.size() > budgets.getOrDefault(literal.measure(), 0))
            .map(literal -> literal.place() + "\t" + literal.measure() + "\t" + literal.size())
            .toList();
    register =
        codeBase
            .text("gradle/test-data.tsv")
            .lines()
            .skip(1)
            .filter(row -> !row.isBlank())
            .map(row -> row.split("\t", -1))
            .toList();
  }

  @Test
  void literalOverItsBudgetFailsUnlessRegisterRowNamesItsPlaceMeasureAndSize() {
    assertThat(literals).isNotEmpty();
    assertThat(overBudget)
        .as("literals over the budgets %s, against gradle/test-data.tsv", budgets)
        .isSubsetOf(
            register.stream()
                .map(columns -> String.join("\t", Arrays.copyOf(columns, 3)))
                .toList());
  }

  @Test
  void registerRowNamingNoLiteralOverItsBudgetOrNoReasonFails() {
    assertThat(register)
        .allSatisfy(columns ->
            assertThat(columns)
                .as("row `%s` of gradle/test-data.tsv", String.join("\t", columns))
                .hasSize(4)
                .noneMatch(String::isBlank)
                .satisfies(row ->
                    assertThat(overBudget).contains(String.join("\t", Arrays.copyOf(row, 3)))));
  }
}
