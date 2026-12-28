package dev.hodos.adapter.profile;

import dev.hodos.core.profile.ProfileException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Stream;
import tools.jackson.databind.JsonNode;

final class Fixtures {

  private static final String EXPECTED = "expected.graph.yml";

  private final ProfileReader reader;
  private final GraphYaml graphs = new GraphYaml();

  Fixtures(ProfileReader reader) {
    this.reader = reader;
  }

  FixtureRun run(Path profile) {
    List<String> differences = new ArrayList<>();
    SortedSet<String> unfired = new TreeSet<>(reader.rules());
    for (Path fixture : listed(present(profile.resolve("fixtures")))) {
      Reading reading = reader.read(files(fixture));
      unfired.removeAll(reading.fired());
      GraphEntries expected = graphs.read(text(present(fixture.resolve(EXPECTED))));
      GraphEntries actual = graphs.read(graphs.write(reading.facts()));
      String name = fixture.getFileName() + ": ";
      differ(name + "%s node `%s`", expected.nodes(), actual.nodes(), node -> field(node, "id"))
          .forEach(differences::add);
      differ(
              name + "%s edge `%s`",
              expected.edges(),
              actual.edges(),
              edge -> field(edge, "from") + " -" + field(edge, "kind") + "-> " + field(edge, "to"))
          .forEach(differences::add);
      differ(
              name + "%s diagnostic `%s`",
              expected.diagnostics(),
              actual.diagnostics(),
              diagnostic -> field(diagnostic, "code") + " " + field(diagnostic, "subject"))
          .forEach(differences::add);
    }
    return new FixtureRun(differences, unfired);
  }

  private static Stream<String> differ(
      String line,
      List<JsonNode> expected,
      List<JsonNode> actual,
      Function<JsonNode, String> name) {
    List<JsonNode> missing = new ArrayList<>(expected);
    actual.forEach(missing::remove);
    List<JsonNode> extra = new ArrayList<>(actual);
    expected.forEach(extra::remove);
    List<String> gone = missing.stream().map(name).toList();
    List<String> added = extra.stream().map(name).toList();
    return Stream.of(
            gone.stream()
                .filter(entry -> !added.contains(entry))
                .map(entry -> List.of("missing", entry)),
            gone.stream()
                .filter(added::contains)
                .distinct()
                .map(entry -> List.of("changed", entry)),
            added.stream()
                .filter(entry -> !gone.contains(entry))
                .map(entry -> List.of("extra", entry)))
        .flatMap(Function.identity())
        .map(entry -> line.formatted(entry.getFirst(), entry.getLast()));
  }

  private static Path present(Path path) {
    if (!Files.exists(path)) {
      throw new ProfileException("A profile test needs " + path + ", which does not exist");
    }
    return path;
  }

  private static String field(JsonNode entry, String key) {
    return entry.path(key).asString();
  }

  private static SortedMap<String, String> files(Path fixture) {
    SortedMap<String, String> files = new TreeMap<>();
    try (Stream<Path> walked = Files.walk(fixture)) {
      walked
          .filter(Files::isRegularFile)
          .filter(file -> !file.equals(fixture.resolve(EXPECTED)))
          .forEach(file ->
              files.put(fixture.relativize(file).toString().replace('\\', '/'), text(file)));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + fixture, e);
    }
    return files;
  }

  private static List<Path> listed(Path folder) {
    try (Stream<Path> listed = Files.list(folder)) {
      return listed.filter(Files::isDirectory).sorted().toList();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + folder, e);
    }
  }

  private static String text(Path file) {
    try {
      return Files.readString(file);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }
}
