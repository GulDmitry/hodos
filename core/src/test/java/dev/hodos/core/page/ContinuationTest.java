package dev.hodos.core.page;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.AlphaChars;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.Size;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Test;

class ContinuationTest {

  @Test
  void resultPastTheCapHoldsAtMostTheCapAndOneContinuationId() {
    String result = "check#requirement:gates requirement check: A gate SHALL read.\n".repeat(30);

    String part =
        new Capped(100).part(result, new Continuation("search", List.of("gate"), 0, "ab"));

    assertThat(Tokens.of(part)).isLessThanOrEqualTo(100);
    assertThat(part)
        .matches(
            "(check#requirement:gates requirement check: A gate SHALL read\\.\n)+"
                + "\ncontinuation: \\S+\n");
  }

  @Property
  boolean partsAskedUntilNoIdIsReturnedJoinToTheUncutResult(
      @ForAll @Size(min = 1, max = 60)
          List<@AlphaChars @StringLength(min = 1, max = 200) String> lines,
      @ForAll @IntRange(min = 30, max = 200) int cap) {
    String result = lines.stream().map(line -> line + "\n").collect(Collectors.joining());
    Capped capped = new Capped(cap);

    List<String> parts =
        Stream.iterate(
                Optional.of(new Continuation("search", List.of("q"), 0, "ab")),
                Optional::isPresent,
                asked ->
                    capped
                        .part(result, asked.orElseThrow())
                        .lines()
                        .filter(line -> line.startsWith("continuation: "))
                        .findFirst()
                        .flatMap(line -> Continuation.of(line.substring(14))))
            .map(asked -> capped.part(result, asked.orElseThrow()))
            .toList();

    return parts.stream().allMatch(part -> Tokens.of(part) <= cap)
        && parts.stream()
            .map(part -> part.replaceAll("\ncontinuation: \\S+\n$", ""))
            .collect(Collectors.joining())
            .equals(result);
  }

  @Test
  void continuationIdOfVerbWithNoArgumentsReadsBack() {
    Continuation asked = new Continuation("route", List.of(), 7, "ab");

    assertThat(Continuation.of(asked.id())).contains(asked);
  }

  @Test
  void continuationAfterIndexChangeSaysSoAndNamesNoPartialResult() {
    Continuation asked = new Continuation("search", List.of("gate", ""), 40, "ab");

    assertThat(asked.refused("search", true, "cd"))
        .contains("the index changed since this continuation id was given; ask again without it");
  }

  @Test
  void continuationOfAnotherVerbIsRefusedNamingBoth() {
    Continuation asked = new Continuation("open", List.of("check#requirement:gates"), 40, "ab");

    assertThat(asked.refused("search", true, "ab"))
        .contains("continuation id belongs to `open`, not to `search`");
  }

  @Test
  void continuationIdReadsBackTheVerbArgumentsOffsetAndIndex() {
    Continuation asked =
        new Continuation("open", List.of("check#requirement:gates", ""), 120, "ab");

    assertThat(Continuation.of(asked.id())).contains(asked);
  }

  @Test
  void continuationWithOtherArgumentCountIsRefused() {
    Continuation asked = new Continuation("open", List.of(), 0, "ab");

    assertThat(asked.refused("open", false, "ab")).isPresent();
  }

  @Test
  void continuationOfNegativeOffsetReadsAsNone() {
    Continuation asked = new Continuation("open", List.of("x"), -3, "ab");

    assertThat(Continuation.of(asked.id())).isEmpty();
  }

  @Test
  void textThatIsNoContinuationIdReadsAsNone() {
    assertThat(Continuation.of("not an id!")).isEmpty();
  }
}
