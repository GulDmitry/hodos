package dev.hodos.adapter.nav;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import dev.hodos.adapter.yaml.StrictYaml;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseClass;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.Origin;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;
import tools.jackson.core.JacksonException;

public final class CaseReader {

  private static final String CLASSES =
      Arrays.stream(CaseClass.values())
          .map(each -> each.name().toLowerCase(Locale.ROOT))
          .collect(Collectors.joining(", "));

  private final StrictYaml yaml = new StrictYaml();

  public List<Case> read(Path directory) {
    List<Path> files;
    try (Stream<Path> walk = Files.walk(directory)) {
      files = walk.filter(file -> file.toString().endsWith(".yml")).sorted().toList();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + directory, e);
    }
    Map<String, String> held = new HashMap<>();
    return files.stream()
        .map(file -> {
          String source = directory.relativize(file).toString().replace('\\', '/');
          Case read = read(source, text(file));
          String other = held.putIfAbsent(read.id(), source);
          if (other != null) {
            throw new CaseException(
                "case `" + read.id() + "` is held by two files: " + other + ", " + source);
          }
          return read;
        })
        .toList();
  }

  public Case read(String source, String text) {
    Keys keys;
    try {
      keys = yaml.bind(yaml.read(text), Keys.class);
    } catch (JacksonException e) {
      throw new CaseException(source + ": " + e.getOriginalMessage(), e);
    }
    String id =
        Optional.ofNullable(keys.id())
            .filter(each -> !each.isBlank())
            .orElseThrow(() -> new CaseException(source + ": names no `id`"));
    String named = "case `" + id + "`";
    String task =
        Optional.ofNullable(keys.task())
            .filter(each -> !each.isBlank())
            .orElseThrow(() -> new CaseException(named + " holds no task"));
    CaseClass caseClass =
        Arrays.stream(CaseClass.values())
            .filter(each -> each.name().equalsIgnoreCase(String.valueOf(keys.caseClass())))
            .findFirst()
            .orElseThrow(() -> new CaseException(named + " names no class of: " + CLASSES));
    List<String> gold =
        Optional.ofNullable(keys.gold()).orElse(List.of()).stream()
            .map(each ->
                Optional.ofNullable(each)
                    .filter(written -> !written.isBlank())
                    .orElseThrow(
                        () -> new CaseException(named + " names a blank gold requirement")))
            .toList();
    if (gold.isEmpty() != (caseClass == CaseClass.CONTROL)) {
      throw new CaseException(
          gold.isEmpty()
              ? named + " holds no gold and is not marked `class: control`"
              : named + " is marked `class: control` and names gold");
    }
    Optional<String> owes = Optional.ofNullable(keys.owes()).filter(each -> !each.isBlank());
    Optional<String> gap = Optional.ofNullable(keys.gap()).filter(each -> !each.isBlank());
    if (owes.isEmpty() == gap.isEmpty()) {
      throw new CaseException(
          named
              + (owes.isEmpty()
                  ? " names neither `owes` nor `gap`"
                  : " names both `owes` and `gap`"));
    }
    return new Case(id, task, gold, caseClass, owes, gap, keys.origin().read());
  }

  private static String text(Path file) {
    try {
      return Files.readString(file);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  private record Keys(
      @Nullable String id,
      @Nullable String task,
      @Nullable List<@Nullable String> gold,
      @JsonProperty("class") @Nullable String caseClass,
      @Nullable String owes,
      @Nullable String gap,
      @Nullable String row,
      @JsonUnwrapped OriginKeys origin) {}

  private record OriginKeys(
      @Nullable String corpus, @Nullable String commit, @Nullable Boolean draft) {

    Origin read() {
      return new Origin(
          Optional.ofNullable(corpus),
          Optional.ofNullable(commit),
          Optional.ofNullable(draft).orElse(true));
    }
  }
}
