package dev.hodos.harness.run;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.Optional;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class InvocationTest {

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "todo                  | todo --start 5 balanced",
        "todo 20 turbo         | todo --start 20 turbo",
        "support 99.5%         | support --until 99.5 balanced",
        "todo reset            | todo --until-reset - balanced",
        "todo refused turbo    | todo --until-refused - turbo",
        "todo 20 go            | todo --start 20 balanced go",
        "todo turbo            | todo --start 5 balanced turbo",
        "todo 20 turbo go      | todo --start 20 turbo go"
      })
  void whenTodoGetsOneBudgetOnePaceAndOneLastFreeArgumentThenTheOptionPaceAndMessageAreThose(
      String arguments, String expected) {
    Optional<Invocation> invocation = Invocation.parse(Arrays.asList(arguments.split(" ")));

    assertThat(invocation)
        .map(parsed ->
            String.join(
                    " ",
                    parsed.mode(),
                    parsed.budgetOption(),
                    parsed.budgetValue(),
                    parsed.pace(),
                    parsed.message().orElse(""))
                .strip())
        .contains(expected);
  }

  @ParameterizedTest
  @ValueSource(strings = {"walk", "todo slow go", "todo 5 slow go", "todo 1 turbo go more"})
  void whenOneModeCallIsMalformedThenThereIsNoInvocation(String arguments) {
    assertThat(Invocation.parse(Arrays.asList(arguments.split(" ")))).isEmpty();
  }
}
