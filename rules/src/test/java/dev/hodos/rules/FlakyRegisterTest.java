package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClasses;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class FlakyRegisterTest {

  private final CodeBase codeBase;
  private final List<String> rows;

  FlakyRegisterTest(CodeBase codeBase) {
    this.codeBase = codeBase;
    rows =
        codeBase
            .text("gradle/flaky-tests.tsv")
            .lines()
            .skip(1)
            .filter(row -> !row.isBlank())
            .toList();
  }

  @Test
  void everyRowHoldsEveryColumn() {
    assertThat(rows)
        .allSatisfy(row ->
            assertThat(row.split("\t", -1))
                .as("row `%s` of gradle/flaky-tests.tsv", row)
                .hasSize(9)
                .noneMatch(String::isBlank)
                .satisfies(columns -> assertThat(columns[7]).matches("[1-9]\\d*"))
                .satisfies(columns ->
                    assertThat("1".equals(columns[7]) || !"-".equals(columns[8]))
                        .as("a repeat names its bug")
                        .isTrue()));
  }

  @Test
  void everyDisabledTestIsRepeatedRowNamingItsBug() {
    Set<String> quarantined =
        rows.stream()
            .map(row -> row.split("\t", -1))
            .filter(columns -> columns.length == 9 && columns[7].matches("[2-9]|[1-9]\\d+"))
            .map(columns -> columns[0] + "\t" + columns[8])
            .collect(Collectors.toSet());

    JavaClasses classes = codeBase.classes();
    Set<String> disabled =
        Stream.concat(
                classes.stream()
                    .flatMap(type ->
                        type.tryGetAnnotationOfType(Disabled.class).stream()
                            .map(annotation -> type.getName() + "\t" + annotation.value())),
                classes.stream()
                    .flatMap(type -> type.getMethods().stream())
                    .flatMap(method ->
                        method.tryGetAnnotationOfType(Disabled.class).stream()
                            .map(annotation ->
                                method.getOwner().getName()
                                    + "#"
                                    + method.getName()
                                    + "\t"
                                    + annotation.value())))
            .collect(Collectors.toSet());

    assertThat(disabled)
        .as("each @Disabled test and its bug, against each repeated row of flaky-tests.tsv")
        .isEqualTo(quarantined);
  }
}
