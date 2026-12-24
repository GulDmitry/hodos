package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.snakeyaml.engine.v2.api.Load;
import org.snakeyaml.engine.v2.api.LoadSettings;

class NativeMetadataTest {

  private final CodeBase codeBase = new CodeBase();

  @Test
  void reflectionMetadataOpensExactlyTheRecordsAndEnumsTheBinaryHolds() {
    Map<?, ?> metadata =
        (Map<?, ?>)
            new Load(LoadSettings.builder().build())
                .loadFromString(
                    codeBase.text(
                        "cli/src/main/resources/META-INF/native-image/dev.hodos/hodos/"
                            + "reachability-metadata.json"));

    assertThat((List<?>) metadata.get("reflection"))
        .as(
            "Jackson binds records and enums by reflection,"
                + " which a native image opens only when listed;"
                + " the build tools and the Gradle plugin are outside the binary")
        .extracting(type -> String.valueOf(((Map<?, ?>) type).get("type")))
        .containsExactlyInAnyOrderElementsOf(
            new ClassFiles()
                .mainRecordsAndEnums(codeBase.classDirectories()).stream()
                    .filter(type -> !type.matches("dev\\.hodos\\.(buildtools|gradle)\\..*"))
                    .toList());
  }
}
