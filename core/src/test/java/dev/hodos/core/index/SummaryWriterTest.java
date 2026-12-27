package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.port.Model;
import dev.hodos.core.port.ModelException;
import dev.hodos.core.port.Turn;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class SummaryWriterTest {

  @Test
  void secondRunOverAnUnchangedTreeCallsNoModelAndKeepsTheEntries() {
    AtomicInteger calls = new AtomicInteger();
    Model model =
        (_, _) -> {
          calls.incrementAndGet();
          return new Turn("check: Gates read.\n- gate reading\n2) tree access", List.of(), 1, 1);
        };
    SummaryWriter writer =
        new SummaryWriter(
            model, new Summary(200), new SummaryWriter.Asking("haiku", Duration.ofSeconds(1)));
    Index index =
        new TestIndexBuilder()
            .requirement("Gates", 1, "check: Gates.")
            .requirement("Links", 6, "check: Links.")
            .build();
    FakeSpecTree tree =
        new FakeSpecTree(
            new Graph(List.of(), List.of(), List.of()),
            Map.of(),
            Map.of("specs/check/spec.md", "A\na\na\na\na\nB\nb\nb\nb\nb\n"));
    SummaryWriter.Written first = writer.write(index, tree, List.of());
    calls.set(0);

    SummaryWriter.Written second = writer.write(index, tree, first.entries());

    assertThat(calls).hasValue(0);
    assertThat(second.entries()).isEqualTo(first.entries());
  }

  @Test
  void oneChangedRequirementMakesOneCall() {
    AtomicInteger calls = new AtomicInteger();
    Model model =
        (_, _) -> {
          calls.incrementAndGet();
          return new Turn("check: Gates read.", List.of(), 1, 1);
        };
    SummaryWriter writer =
        new SummaryWriter(
            model, new Summary(200), new SummaryWriter.Asking("haiku", Duration.ofSeconds(1)));
    Index index =
        new TestIndexBuilder()
            .requirement("Gates", 1, "check: Gates.")
            .requirement("Links", 6, "check: Links.")
            .build();
    SummaryWriter.Written first =
        writer.write(
            index,
            new FakeSpecTree(
                new Graph(List.of(), List.of(), List.of()),
                Map.of(),
                Map.of("specs/check/spec.md", "A\na\na\na\na\nB\nb\nb\nb\nb\n")),
            List.of());
    calls.set(0);

    SummaryWriter.Written second =
        writer.write(
            index,
            new FakeSpecTree(
                new Graph(List.of(), List.of(), List.of()),
                Map.of(),
                Map.of("specs/check/spec.md", "A\na\na\na\na\nB\nb\nb\nb\nchanged\n")),
            first.entries());

    assertThat(calls).hasValue(1);
    assertThat(second.calls()).isEqualTo(1);
    assertThat(second.entries()).hasSize(2);
  }

  @Test
  void answerLineAndQueriesAreKeptWithTheModelNameAndCapabilityPrefix() {
    Model model =
        (_, _) ->
            new Turn("A gate reads the tree.\n- gate reading\n2) tree access", List.of(), 1, 1);
    SummaryWriter writer =
        new SummaryWriter(
            model, new Summary(200), new SummaryWriter.Asking("haiku", Duration.ofSeconds(1)));
    Index index = new TestIndexBuilder().requirement("Gates", 1, "check: Gates.").build();
    FakeSpecTree tree =
        new FakeSpecTree(
            new Graph(List.of(), List.of(), List.of()),
            Map.of(),
            Map.of("specs/check/spec.md", "A\na\na\na\na\nB\nb\nb\nb\nb\n"));

    GeneratedSummary kept = writer.write(index, tree, List.of()).entries().getFirst();

    assertThat(kept)
        .isEqualTo(
            GeneratedSummary.of(
                "check#requirement:gates",
                "A\na\na\na\na\n",
                "check: A gate reads the tree.",
                List.of("gate reading", "tree access"),
                "haiku"));
  }

  @Test
  void modelThatFailsStopsTheCallsAndNamesTheRequirement() {
    AtomicInteger calls = new AtomicInteger();
    Model model =
        (_, _) -> {
          calls.incrementAndGet();
          throw new ModelException("no answer");
        };
    SummaryWriter writer =
        new SummaryWriter(
            model, new Summary(200), new SummaryWriter.Asking("haiku", Duration.ofSeconds(1)));
    Index index =
        new TestIndexBuilder()
            .requirement("Gates", 1, "check: Gates.")
            .requirement("Links", 6, "check: Links.")
            .build();
    FakeSpecTree tree =
        new FakeSpecTree(
            new Graph(List.of(), List.of(), List.of()),
            Map.of(),
            Map.of("specs/check/spec.md", "A\na\na\na\na\nB\nb\nb\nb\nb\n"));

    SummaryWriter.Written written = writer.write(index, tree, List.of());

    assertThat(calls).hasValue(1);
    assertThat(written.calls()).isEqualTo(1);
    assertThat(written.failure()).hasValue("check#requirement:gates: no answer");
    assertThat(written.entries()).isEmpty();
  }

  @Test
  void entriesComeInOrderOfRequirementIdWhateverTheOrderOfTheIndex() {
    Model model = (_, _) -> new Turn("A sentence.", List.of(), 1, 1);
    SummaryWriter writer =
        new SummaryWriter(
            model, new Summary(200), new SummaryWriter.Asking("haiku", Duration.ofSeconds(1)));
    Index index =
        new TestIndexBuilder()
            .requirement("Links", 6, "check: Links.")
            .requirement("Gates", 1, "check: Gates.")
            .build();
    FakeSpecTree tree =
        new FakeSpecTree(
            new Graph(List.of(), List.of(), List.of()),
            Map.of(),
            Map.of("specs/check/spec.md", "A\na\na\na\na\nB\nb\nb\nb\nb\n"));

    SummaryWriter.Written written = writer.write(index, tree, List.of());

    assertThat(written.entries())
        .extracting(GeneratedSummary::id)
        .containsExactly("check#requirement:gates", "check#requirement:links");
  }

  @Test
  void capabilityIsNotAskedAndBlankLinesOfTheAnswerAreNotQueries() {
    AtomicInteger calls = new AtomicInteger();
    Model model =
        (_, _) -> {
          calls.incrementAndGet();
          return new Turn("A gate reads.\n\n- gate reading\n   \n- tree access", List.of(), 1, 1);
        };
    SummaryWriter writer =
        new SummaryWriter(
            model, new Summary(200), new SummaryWriter.Asking("haiku", Duration.ofSeconds(1)));
    Index index =
        new TestIndexBuilder()
            .capability("check", "specs/check/spec.md", "gates")
            .requirement("Gates", 1, "check: Gates.")
            .build();
    FakeSpecTree tree =
        new FakeSpecTree(
            new Graph(List.of(), List.of(), List.of()),
            Map.of(),
            Map.of("specs/check/spec.md", "A\na\na\na\na\nB\nb\nb\nb\nb\n"));

    SummaryWriter.Written written = writer.write(index, tree, List.of());

    assertThat(calls).hasValue(1);
    assertThat(written.entries().getFirst().queries())
        .containsExactly("gate reading", "tree access");
  }
}
