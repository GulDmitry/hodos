package dev.hodos.cli;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.random.RandomGenerator;
import java.util.random.RandomGeneratorFactory;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

final class TestGeneratedTreeBuilder {

  static final int REQUIREMENTS = 4;

  private final RandomGenerator random;
  private final int capabilities;

  TestGeneratedTreeBuilder(long seed, int capabilities) {
    random = RandomGeneratorFactory.of("L64X128MixRandom").create(seed);
    this.capabilities = capabilities;
  }

  int requirements() {
    return capabilities * REQUIREMENTS;
  }

  void write(Path root) throws IOException {
    Path specs = root.resolve("openspec/specs");
    Files.createDirectories(specs);
    Files.writeString(specs.resolve("README.md"), index());
    for (int each = 0; each < capabilities; each++) {
      Files.createDirectories(specs.resolve(name(each)));
      Files.writeString(specs.resolve(name(each)).resolve("spec.md"), capability(each));
    }
  }

  private String index() {
    return "# Specs\n\n"
        + IntStream.range(0, capabilities)
            .mapToObj(each -> "- [" + name(each) + "](" + name(each) + "/spec.md)\n")
            .collect(Collectors.joining());
  }

  private String capability(int at) {
    StringBuilder text = new StringBuilder();
    text.append("# %s Specification\n\n## Requirements\n\n".formatted(name(at)));
    for (int each = 0; each < REQUIREMENTS; each++) {
      int other = random.nextInt(capabilities);
      String title = word();
      String actor = word();
      String subject = word();
      String more =
          IntStream.range(0, random.nextInt(8))
              .mapToObj(_ -> " and " + word())
              .collect(Collectors.joining());
      String scenario = word();
      String trigger = word();
      text.append(
          """
          ### Requirement: %s %d
          The %s SHALL read the %s of `%s`%s.

          #### Scenario: %s
          - **WHEN** a %s runs
          - **THEN** it reads [%s](../%s/spec.md)

          """
              .formatted(
                  title,
                  each,
                  actor,
                  subject,
                  name(other),
                  more,
                  scenario,
                  trigger,
                  name(other),
                  name(other)));
    }
    return text.toString();
  }

  private String word() {
    return words().get(random.nextInt(words().size()));
  }

  private static String name(int at) {
    return "capability-" + at;
  }

  private static List<String> words() {
    return List.of(
        "gate", "link", "tree", "index", "page", "node", "edge", "scope", "route", "shape");
  }
}
