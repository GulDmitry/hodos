package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.index.Verb;
import dev.hodos.core.page.Tokens;
import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class AnySizeTest {

  @TempDir private Path small;
  @TempDir private Path large;

  @ParameterizedTest
  @EnumSource(Verb.class)
  void whenTheTreeIsTenTimesLargerThenAVerbsAnswerPageIsNoLarger(Verb verb) throws IOException {
    new TestGeneratedTreeBuilder(7, 10).write(small);
    new TestGeneratedTreeBuilder(7, 100).write(large);

    TestVerbRunBuilder.Run before = TestVerbRunBuilder.verb(small, verb);
    TestVerbRunBuilder.Run after = TestVerbRunBuilder.verb(large, verb);

    assertThat(after.answer().length())
        .isLessThanOrEqualTo(
            Math.max(before.answer().length(), Tokens.chars(TestVerbRunBuilder.PAGE_TOKENS) + 200));
  }

  @ParameterizedTest
  @EnumSource(Verb.class)
  void
      whenTheTreeIsTenTimesLargerThenAVerbReadsAtMostFourMoreIndexBlocksALookupAndOpensNoMoreSourceFiles(
          Verb verb) throws IOException {
    new TestGeneratedTreeBuilder(7, 10).write(small);
    new TestGeneratedTreeBuilder(7, 100).write(large);

    TestVerbRunBuilder.Run before = TestVerbRunBuilder.verb(small, verb);
    TestVerbRunBuilder.Run after = TestVerbRunBuilder.verb(large, verb);

    assertThat(after.indexReads()).isLessThanOrEqualTo(before.indexReads() + 4 * after.lookups());
    assertThat(after.sourcesOpened().size()).isLessThanOrEqualTo(before.sourcesOpened().size());
  }

  @ParameterizedTest
  @EnumSource(Verb.class)
  void whenTheTreeIsTenTimesLargerThenAVerbAllocatesAtMostTwiceTheBytes(Verb verb)
      throws IOException {
    new TestGeneratedTreeBuilder(7, 10).write(small);
    new TestGeneratedTreeBuilder(7, 100).write(large);

    TestVerbRunBuilder.Run before = TestVerbRunBuilder.verb(small, verb);
    TestVerbRunBuilder.Run after = TestVerbRunBuilder.verb(large, verb);

    assertThat(after.allocated()).isLessThanOrEqualTo(2 * before.allocated());
  }

  @Test
  void whenATreeIsTenTimesLargerThenAPageGateStillHoldsOnePageAtATime() throws IOException {
    new TestGeneratedTreeBuilder(7, 10).write(small);
    new TestGeneratedTreeBuilder(7, 100).write(large);

    TestVerbRunBuilder.Run before = TestVerbRunBuilder.pageGate(small);
    TestVerbRunBuilder.Run after = TestVerbRunBuilder.pageGate(large);

    assertThat(after.sourcesOpened()).hasSize(101);
    assertThat(after.allocated() / 101).isLessThanOrEqualTo(2 * (before.allocated() / 11));
  }
}
