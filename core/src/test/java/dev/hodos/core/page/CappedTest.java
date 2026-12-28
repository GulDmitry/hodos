package dev.hodos.core.page;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class CappedTest {

  @Test
  void resultOfExactlyTheCapIsWholeWithNoContinuation() {
    String result = "x".repeat(39) + "\n";

    assertThat(new Capped(10).part(result, new Continuation("search", List.of("x"), 0, "ab")))
        .isEqualTo(result);
  }

  @Test
  void cutInsideLineNeverSplitsSurrogatePair() {
    String result = "a" + "😀".repeat(63) + "b".repeat(80);

    String part = new Capped(40).part(result, new Continuation("open", List.of("x"), 0, "ab"));

    assertThat(part.indexOf("\ncontinuation")).isEqualTo(123);
  }

  @Test
  void partWhoseOnlyLineIsTheContinuationIsCut() {
    assertThat(Capped.cut("\ncontinuation: ab\n")).isTrue();
  }

  @Test
  void partOfLongAnswerHoldsNoMoreThanTheCapWithItsContinuationLine() {
    String part =
        new Capped(40).part("x".repeat(500), new Continuation("open", List.of("x"), 0, "ab"));

    assertThat(part).hasSizeLessThanOrEqualTo(160).endsWith("\n");
    assertThat(Capped.cut(part)).isTrue();
  }

  @Test
  void whenAnAnswerIsAskedInPagesThenThePartsJoinedEqualTheWholeAndNoPageAsksForLinesPastItself() {
    List<String> lines =
        IntStream.range(0, 52)
            .mapToObj(at -> String.format("%03d", at) + "x".repeat(396) + "\n")
            .toList();
    Capped capped = new Capped(2000);
    Function<Continuation, FakePage> page =
        asked -> {
          FakeRecordingLines source = new FakeRecordingLines(lines);
          return new FakePage(capped.part(source, asked), source.asks());
        };

    List<FakePage> pages =
        Stream.iterate(
                Optional.of(new Continuation("open", List.of("x"), 0, "ab")),
                Optional::isPresent,
                asked -> page.apply(asked.orElseThrow()).next())
            .map(asked -> page.apply(asked.orElseThrow()))
            .toList();

    assertThat(pages).hasSizeGreaterThan(2);
    assertThat(
            pages.stream()
                .map(each -> each.part().replaceAll("\ncontinuation: \\S+\n$", ""))
                .collect(Collectors.joining()))
        .isEqualTo(String.join("", lines));
    assertThat(pages)
        .allSatisfy(each ->
            assertThat(each.asks())
                .hasSizeLessThanOrEqualTo(
                    each.part().replaceAll("\ncontinuation: \\S+\n$", "").length() / 400 + 1));
  }

  @Test
  void whenOneLineAlonePassesThePageThenItIsCutInsideAndContinued() {
    String whole = "a" + "😀".repeat(200);
    Capped capped = new Capped(40);

    String part = capped.part(whole, new Continuation("open", List.of("x"), 0, "ab"));
    String body = part.substring(0, part.indexOf("\ncontinuation: "));
    Optional<Continuation> next =
        Continuation.of(part.substring(part.indexOf("continuation: ") + 14).strip());

    assertThat(Capped.cut(part)).isTrue();
    assertThat(whole).startsWith(body).hasSizeGreaterThan(body.length());
    assertThat(Character.isHighSurrogate(body.charAt(body.length() - 1))).isFalse();
    assertThat(next).isPresent();
    assertThat(capped.part(whole, next.orElseThrow()))
        .startsWith(whole.substring(body.length(), body.length() + 2));
  }

  private record FakePage(String part, List<Integer> asks) {

    Optional<Continuation> next() {
      return part.lines()
          .filter(line -> line.startsWith("continuation: "))
          .findFirst()
          .flatMap(line -> Continuation.of(line.substring(14)));
    }
  }
}
