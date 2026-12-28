package dev.hodos.cli;

import dev.hodos.cli.compose.Gates;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

final class TestTreeBuilder {

  static final String LEDGER_PAGE =
      """
      # pay Specification

      ## Purpose
      Paying.

      ## Requirements

      ### Requirement: A user pays
      A user SHALL pay through `Ledger`.

      #### Scenario: Card
      - **WHEN** a user pays by card
      - **THEN** the order is paid
      """;

  static final String REFUND_PAGE =
      """
      # pay Specification

      ## Purpose
      Paying.

      ## Requirements

      ### Requirement: A user pays
      A user SHALL pay by card.

      #### Scenario: Card
      - **WHEN** a user pays by card
      - **THEN** the order is paid

      ### Requirement: A user is refunded
      A user SHALL be refunded.

      #### Scenario: Refund
      - **WHEN** a refund is asked
      - **THEN** it is paid back
      """;

  private final Path root;

  TestTreeBuilder(Path root) {
    this.root = root;
  }

  Path specNamingLedger(String page) throws IOException {
    Path spec = root.resolve("openspec/specs/pay/spec.md");
    Files.createDirectories(spec.getParent());
    Files.createDirectories(root.resolve("src/demo"));
    Files.writeString(spec, page);
    Files.writeString(root.resolve("src/demo/Ledger.java"), "package demo;\n\nclass Ledger {}\n");
    Files.writeString(root.resolve("hodos.yml"), "code: {sources: [src]}\n");
    Files.writeString(root.resolve(".gitignore"), ".hodos/\n");
    return spec;
  }

  Path stand(String fixture) throws IOException, URISyntaxException {
    Path source =
        Path.of(Objects.requireNonNull(getClass().getResource("/.stand/" + fixture)).toURI());
    copy(source, root);
    Files.createDirectories(root.resolve(".git"));
    Files.writeString(root.resolve(".gitignore"), "*.local.txt\n");
    return root;
  }

  static Stream<Arguments> standFixtures() throws IOException, URISyntaxException {
    Path stand =
        Path.of(Objects.requireNonNull(TestTreeBuilder.class.getResource("/.stand")).toURI());
    List<Arguments> fixtures;
    try (Stream<Path> walk = Files.walk(stand)) {
      fixtures =
          walk.filter(file -> file.endsWith("expected.txt"))
              .map(file -> stand.relativize(Objects.requireNonNull(file.getParent())))
              .filter(plant -> plant.getNameCount() == 2)
              .filter(plant -> Gates.descriptions().containsKey(plant.getName(0).toString()))
              .sorted()
              .map(plant -> Arguments.of(plant.getName(0).toString(), plant.toString()))
              .toList();
    }
    return fixtures.stream();
  }

  static Stream<Arguments> pageGateFixtures() throws IOException, URISyntaxException {
    return standFixtures()
        .filter(fixture ->
            Set.of("size", "lines", "leaks", "markers", "commands")
                .contains(String.valueOf(fixture.get()[0])));
  }

  Path standWithout(String fixture, String file) {
    try {
      Path tree = stand(fixture);
      Path gone = tree.resolve(file);
      Files.delete(gone);
      for (Path folder = Objects.requireNonNull(gone.getParent());
          !folder.equals(tree) && empty(folder);
          folder = Objects.requireNonNull(folder.getParent())) {
        Files.delete(folder);
      }
      return tree;
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot copy " + fixture, e);
    } catch (URISyntaxException e) {
      throw new IllegalArgumentException(fixture, e);
    }
  }

  Path own(String folder) throws IOException {
    copy(Path.of(System.getProperty("hodos.root")).resolve(folder), root.resolve(folder));
    return root;
  }

  Path profiled(String profile, String fixture) throws IOException {
    Path folder = Path.of(System.getProperty("hodos.root")).resolve(profile);
    copy(folder.resolve("fixtures").resolve(fixture), root);
    Path named = root.resolve("profiles").resolve(folder.getFileName().toString());
    Files.createDirectories(named);
    Files.copy(folder.resolve("profile.yml"), named.resolve("profile.yml"));
    return root;
  }

  private static boolean empty(Path folder) throws IOException {
    try (Stream<Path> entries = Files.list(folder)) {
      return entries.findAny().isEmpty();
    }
  }

  private static void copy(Path source, Path target) throws IOException {
    List<Path> files;
    try (Stream<Path> walk = Files.walk(source)) {
      files = walk.filter(Files::isRegularFile).toList();
    }
    files.forEach(file -> copy(source, file, target));
  }

  private static void copy(Path source, Path file, Path into) {
    Path target = into.resolve(source.relativize(file).toString());
    try {
      Files.createDirectories(Objects.requireNonNull(target.getParent()));
      Files.copy(file, target);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot copy " + file, e);
    }
  }
}
