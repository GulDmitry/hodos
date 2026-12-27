package dev.hodos.buildtools;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.stream.Stream;

public final class FixTrailers {

  private static final String CLASS = "Class";
  private static final String UNCAUGHT = "Uncaught";
  private static final String PREVENTS = "Prevents";
  private static final String LEFT_RED = "left-red";
  private static final Duration REPEAT = Duration.ofDays(14);

  private final List<String> classes = FixVocabulary.classes();
  private final List<Commit> fixes;

  FixTrailers(String historyLog) {
    fixes = Commit.log(historyLog).stream().filter(Commit::isFix).toList();
  }

  public static void main(String[] args) {
    List<String> findings = new FixTrailers(read(args[1])).judge(read(args[0]));
    if (!findings.isEmpty()) {
      throw new IllegalStateException(
          "fixes without their postmortem:\n  " + String.join("\n  ", findings));
    }
  }

  List<String> judge(String changeLog) {
    return Commit.log(changeLog).stream()
        .filter(Commit::isFix)
        .flatMap(fix ->
            Stream.of(
                    missing(fix),
                    outsideVocabulary(fix),
                    layers(fix),
                    kinds(fix),
                    repeats(fix),
                    leftRed(fix))
                .flatMap(s -> s))
        .toList();
  }

  private static Stream<String> missing(Commit fix) {
    return Stream.of(Commit.CASE, CLASS, UNCAUGHT, PREVENTS)
        .filter(key -> fix.values(key).isEmpty())
        .map(key -> "commit %s carries a fix trailer but no `%s`".formatted(fix.sha(), key));
  }

  private Stream<String> outsideVocabulary(Commit fix) {
    return fix.values(CLASS).stream()
        .map(FixVocabulary::firstWord)
        .filter(defect -> !classes.contains(defect))
        .map(defect ->
            "commit %s: `Class` `%s` is none of %s"
                .formatted(fix.sha(), defect, String.join(", ", classes)));
  }

  private static Stream<String> layers(Commit fix) {
    return fix.values(UNCAUGHT).stream()
        .map(FixVocabulary::firstWord)
        .filter(layer -> FixVocabulary.named(layer, UncaughtLayer.class).isEmpty())
        .map(layer ->
            "commit %s: `Uncaught` layer `%s` is none of %s"
                .formatted(fix.sha(), layer, FixVocabulary.list(UncaughtLayer.class)));
  }

  private static Stream<String> kinds(Commit fix) {
    return fix.values(PREVENTS).stream()
        .map(FixVocabulary::firstWord)
        .filter(kind -> FixVocabulary.named(kind, Prevention.class).isEmpty())
        .map(kind ->
            "commit %s: `Prevents` kind `%s` is none of %s"
                .formatted(fix.sha(), kind, FixVocabulary.list(Prevention.class)));
  }

  private Stream<String> repeats(Commit fix) {
    boolean structural =
        fix.values(PREVENTS).stream()
            .map(value -> FixVocabulary.named(FixVocabulary.firstWord(value), Prevention.class))
            .anyMatch(kind -> kind.isPresent() && kind.get() != Prevention.SCENARIO);
    return structural
        ? Stream.empty()
        : fix.values(CLASS).stream()
            .flatMap(defect ->
                fixes.stream()
                    .filter(earlier -> isRepeatedBy(earlier, fix, defect))
                    .map(earlier ->
                        ("commit %s repeats class `%s` of commit %s: `Prevents` names a rule test,"
                                + " a linter row or a type, not a scenario alone")
                            .formatted(fix.sha(), defect, earlier.sha())));
  }

  private static Stream<String> leftRed(Commit fix) {
    boolean scenarioAlone =
        fix.values(PREVENTS).stream()
            .map(value -> FixVocabulary.named(FixVocabulary.firstWord(value), Prevention.class))
            .noneMatch(kind -> kind.isPresent() && kind.get() != Prevention.SCENARIO);
    return fix.values(CLASS).stream().map(FixVocabulary::firstWord).anyMatch(LEFT_RED::equals)
            && scenarioAlone
        ? Stream.of(
            ("commit %s fixes a red an earlier commit left: `Prevents` names a rule test, a linter"
                    + " row or a type, not a scenario alone")
                .formatted(fix.sha()))
        : Stream.empty();
  }

  private static boolean isRepeatedBy(Commit earlier, Commit fix, String defect) {
    return !earlier.sha().equals(fix.sha())
        && earlier.values(CLASS).contains(defect)
        && !earlier.date().isAfter(fix.date())
        && !earlier.date().isBefore(fix.date().minus(REPEAT));
  }

  private static String read(String file) {
    try {
      return Files.readString(Path.of(file));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }
}
