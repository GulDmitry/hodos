package dev.hodos.buildtools;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.offset;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MutationScoreTest {

  @TempDir private Path directory;

  @Test
  void whenTheReportsHoldKilledAndSurvivingMutantsThenTheScoreIsKilledOverAllLessTheEquivalentRows()
      throws IOException {
    Path report =
        Files.writeString(
            directory.resolve("mutations.xml"),
            """
            <mutations>
            <mutation detected='true' status='KILLED'><sourceFile>A.java</sourceFile><mutatedClass>a.A</mutatedClass><mutatedMethod>run</mutatedMethod><lineNumber>1</lineNumber><mutator>org.pitest.X.NegateConditionalsMutator</mutator><description>d</description></mutation>
            <mutation detected='true' status='TIMED_OUT'><sourceFile>A.java</sourceFile><mutatedClass>a.A</mutatedClass><mutatedMethod>run</mutatedMethod><lineNumber>2</lineNumber><mutator>org.pitest.X.NegateConditionalsMutator</mutator><description>d</description></mutation>
            <mutation detected='false' status='SURVIVED'><sourceFile>A.java</sourceFile><mutatedClass>a.A</mutatedClass><mutatedMethod>flush</mutatedMethod><lineNumber>3</lineNumber><mutator>org.pitest.X.VoidMethodCallMutator</mutator><description>d</description></mutation>
            <mutation detected='false' status='NO_COVERAGE'><sourceFile>A.java</sourceFile><mutatedClass>a.A</mutatedClass><mutatedMethod>run</mutatedMethod><lineNumber>4</lineNumber><mutator>org.pitest.X.VoidMethodCallMutator</mutator><description>d</description></mutation>
            <mutation detected='false' status='NON_VIABLE'><sourceFile>A.java</sourceFile><mutatedClass>a.A</mutatedClass><mutatedMethod>run</mutatedMethod><lineNumber>5</lineNumber><mutator>org.pitest.X.VoidMethodCallMutator</mutator><description>d</description></mutation>
            </mutations>
            """);
    MutationScore score =
        new MutationScore(
            "class\tmethod\tmutator\treason\na.A\tflush\tVoidMethodCallMutator\tno test\n");

    MutationScore.Score result = score.of(List.of(report));

    assertThat(result).isEqualTo(new MutationScore.Score(2, 4, 1));
    assertThat(result.percent()).isCloseTo(66.67, offset(0.01));
    assertThat(result.line()).isEqualTo("mutation score 66.7%: 2 killed of 4, less 1 equivalent");
  }
}
