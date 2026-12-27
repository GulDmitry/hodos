package dev.hodos.buildtools;

final class TestHotSpotsLogBuilder {

  static final String LOG =
      """
      \u001ea1\u001f2026-12-20T10:00:00Z\u001fClass\u001cboundary\u001f\n
      core/src/main/java/dev/hodos/Alpha.java
      core/src/test/java/dev/hodos/AlphaTest.java
      \u001eb2\u001f2026-12-22T10:00:00Z\u001fClass\u001cboundary\u001f\n
      core/src/main/java/dev/hodos/Alpha.java
      core/src/main/java/dev/hodos/Beta.java
      \u001ec3\u001f2026-12-23T10:00:00Z\u001fCase\u001cnew x\u001f\n
      core/src/main/java/dev/hodos/Beta.java
      """;

  private TestHotSpotsLogBuilder() {}
}
