package dev.hodos.buildtools;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class ChangedLinesTest {

  @Test
  void anAddedHunkGivesEachOfItsLinesForItsFile() {
    ChangedLines changed =
        ChangedLines.of(
            """
            diff --git a/check/src/main/java/dev/hodos/check/LinksGate.java b/check/src/main/java/dev/hodos/check/LinksGate.java
            index 1111111..2222222 100644
            --- a/check/src/main/java/dev/hodos/check/LinksGate.java
            +++ b/check/src/main/java/dev/hodos/check/LinksGate.java
            @@ -8 +8,2 @@ final class LinksGate {
            -  int height;
            +++ b/a line whose text looks like a header
            +  int width;
            @@ -20 +22 @@ final class LinksGate {
            -  int old;
            +  int depth;
            diff --git a/core/src/main/java/dev/hodos/core/Link.java b/core/src/main/java/dev/hodos/core/Link.java
            index 3333333..4444444 100644
            --- a/core/src/main/java/dev/hodos/core/Link.java
            +++ b/core/src/main/java/dev/hodos/core/Link.java
            @@ -3,0 +4 @@ record Link {
            +  int target;
            """,
            List.of());

    assertThat(changed.touches("dev/hodos/check/LinksGate.java", 7)).isFalse();
    assertThat(changed.touches("dev/hodos/check/LinksGate.java", 8)).isTrue();
    assertThat(changed.touches("dev/hodos/check/LinksGate.java", 9)).isTrue();
    assertThat(changed.touches("dev/hodos/check/LinksGate.java", 10)).isFalse();
    assertThat(changed.touches("dev/hodos/check/LinksGate.java", 22)).isTrue();
    assertThat(changed.touches("dev/hodos/check/LinksGate.java", 23)).isFalse();
    assertThat(changed.touches("dev/hodos/core/Link.java", 4)).isTrue();
    assertThat(changed.touches("dev/hodos/core/Link.java", 8)).isFalse();
    assertThat(changed.touches("a line whose text looks like a header", 8)).isFalse();
  }

  @Test
  void aDeletedHunkGivesNoLine() {
    ChangedLines changed =
        ChangedLines.of(
            """
            diff --git a/core/src/main/java/dev/hodos/core/Link.java b/core/src/main/java/dev/hodos/core/Link.java
            index 3333333..4444444 100644
            --- a/core/src/main/java/dev/hodos/core/Link.java
            +++ b/core/src/main/java/dev/hodos/core/Link.java
            @@ -5,2 +4,0 @@ record Link {
            -  int width;
            -  int depth;
            diff --git a/core/src/main/java/dev/hodos/core/Gone.java b/core/src/main/java/dev/hodos/core/Gone.java
            deleted file mode 100644
            index 5555555..0000000
            --- a/core/src/main/java/dev/hodos/core/Gone.java
            +++ /dev/null
            @@ -1 +0,0 @@
            -record Gone() {}
            """,
            List.of());

    assertThat(changed.touches("dev/hodos/core/Link.java", 4)).isFalse();
    assertThat(changed.touches("dev/hodos/core/Link.java", 5)).isFalse();
    assertThat(changed.touches("dev/hodos/core/Gone.java", 1)).isFalse();
  }

  @Test
  void aFileWithOnlyDeletedLinesGivesNoRow() {
    ChangedLines changed =
        ChangedLines.of(
            """
            diff --git a/core/src/main/java/dev/hodos/core/Link.java b/core/src/main/java/dev/hodos/core/Link.java
            index 3333333..4444444 100644
            --- a/core/src/main/java/dev/hodos/core/Link.java
            +++ b/core/src/main/java/dev/hodos/core/Link.java
            @@ -5,2 +4,0 @@ record Link {
            -  int width;
            -  int depth;
            """,
            List.of());

    assertThat(changed.rows()).isEmpty();
  }

  @Test
  void anUntrackedFileGivesEveryLine() {
    ChangedLines changed =
        ChangedLines.of("", List.of("check/src/main/java/dev/hodos/check/ShapeGate.java"));

    assertThat(changed.touches("dev/hodos/check/ShapeGate.java", 1)).isTrue();
    assertThat(changed.touches("dev/hodos/check/ShapeGate.java", 300)).isTrue();
    assertThat(changed.touches("dev/hodos/check/LinksGate.java", 1)).isFalse();
  }

  @Test
  void theRowsListEachChangedLineByItsPathUnderTheSourceRootAndAnUntrackedFileWhole() {
    ChangedLines changed =
        ChangedLines.of(
            """
            +++ b/check/src/main/java/dev/hodos/check/LinksGate.java
            @@ -8 +8,2 @@ final class LinksGate {
            -  int height;
            +  int width;
            +  int depth;
            """,
            List.of("core/src/main/java/dev/hodos/core/Link.java"));

    assertThat(changed.rows())
        .isEqualTo("dev/hodos/check/LinksGate.java:8,9\ndev/hodos/core/Link.java:*\n");
  }
}
