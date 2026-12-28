package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class TaskGraphTest {

  @Test
  void whenTaskIsReachedThroughFinalizerThenItIsInTheReach() {
    TaskGraph graph = new TaskGraph(":a:test=:a:classes|:a:report;:a:report=:a:test|");

    assertThat(graph.reached(":a:test")).containsExactly(":a:classes", ":a:report", ":a:test");
  }

  @Test
  void whenTaskIsReachedThroughDependencyThenItIsInTheReach() {
    TaskGraph graph = new TaskGraph(":gate=:a:build,:b:build|;:b:build=:b:test|");

    assertThat(graph.reached(":gate")).containsExactly(":a:build", ":b:build", ":b:test", ":gate");
  }

  @Test
  void whenTwoTasksDependOnEachOtherThenTheWalkEnds() {
    TaskGraph graph = new TaskGraph(":a=:b|;:b=:a|");

    assertThat(graph.reached(":a")).containsExactly(":a", ":b");
  }

  @Test
  void whenModulesAreNamedThenTheNamedTaskOfEachIsReached() {
    TaskGraph graph = new TaskGraph(":a:test=:a:classes|;:b:test=:b:classes|");

    assertThat(graph.reachedFromEach(List.of(":a", ":b"), "test"))
        .containsExactly(":a:classes", ":a:test", ":b:classes", ":b:test");
  }

  @Test
  void whenNoTaskIsNamedThenNothingIsReached() {
    assertThat(new TaskGraph("").reached()).isEmpty();
  }

  @Test
  void whenTaskHasNoRowThenOnlyItIsReached() {
    assertThat(new TaskGraph(":a=:b|").reached(":c")).containsExactly(":c");
  }
}
