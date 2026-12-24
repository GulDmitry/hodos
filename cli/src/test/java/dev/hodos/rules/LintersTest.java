package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class LintersTest {

  private final CodeBase codeBase;

  LintersTest(CodeBase codeBase) {
    this.codeBase = codeBase;
  }

  @Test
  void everyRuleLeftOutOfPmdHasOneRowNamingItsOwnerOrReason() {
    List<String> excluded =
        Pattern.compile("<exclude name=\"(\\w+)\"/>")
            .matcher(codeBase.text("gradle/pmd/ruleset.xml"))
            .results()
            .map(result -> result.group(1))
            .toList();
    List<String> rows =
        Pattern.compile("(?m)^pmd\t(\\w+)\t(?:owned|contradicts|needs-config|on)\t\\S.*$")
            .matcher(codeBase.text("gradle/linters.tsv"))
            .results()
            .map(result -> result.group(1))
            .toList();

    assertThat(excluded).doesNotHaveDuplicates().containsExactlyInAnyOrderElementsOf(rows);
  }

  @Test
  void noRuleListedAsLeftOutOfCheckstyleIsConfigured() {
    String configured =
        codeBase.text("gradle/checkstyle/checkstyle.xml").replaceAll("(?s)<!--.*?-->", "");
    List<String> leftOut =
        Pattern.compile("(?m)^checkstyle\t(\\w+)\t(?:owned|contradicts|needs-config)\t\\S.*$")
            .matcher(codeBase.text("gradle/linters.tsv"))
            .results()
            .map(result -> result.group(1))
            .toList();

    assertThat(leftOut)
        .isNotEmpty()
        .doesNotHaveDuplicates()
        .noneMatch(rule -> configured.contains("<module name=\"" + rule + "\""));
  }

  @Test
  void theRuleRefusingTestWithoutAssertionIsOn() {
    assertThat(codeBase.text("gradle/pmd/ruleset.xml"))
        .contains("<rule ref=\"category/java/bestpractices.xml/UnitTestShouldIncludeAssert\">");
    assertThat(codeBase.text("gradle/linters.tsv").lines())
        .anyMatch(row -> row.startsWith("pmd\tUnitTestShouldIncludeAssert\ton\t"));
  }

  @Test
  void everyRowNamesToolRuleVerdictAndReason() {
    assertThat(codeBase.text("gradle/linters.tsv").lines().skip(1))
        .allMatch(row ->
            row.matches("(pmd|checkstyle)\t\\w+\t(owned|contradicts|needs-config|on)\t\\S.*"));
    assertThat(
            Pattern.compile("(?m)^(\\w+\t\\w+)\t")
                .matcher(codeBase.text("gradle/linters.tsv"))
                .results()
                .map(MatchResult::group))
        .doesNotHaveDuplicates();
  }
}
