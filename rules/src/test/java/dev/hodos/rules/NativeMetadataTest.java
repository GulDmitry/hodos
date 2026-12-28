package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClass;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@ExtendWith(SharedCodeBase.class)
class NativeMetadataTest {

  private final JsonMapper mapper = JsonMapper.builder().build();
  private final CodeBase codeBase;

  NativeMetadataTest(CodeBase codeBase) {
    this.codeBase = codeBase;
  }

  @Test
  void reflectionMetadataOpensExactlyTheRecordsAndEnumsTheBinaryHolds() {
    JsonNode metadata =
        mapper.readTree(
            codeBase.text(
                "cli/src/main/resources/META-INF/native-image/dev.hodos/hodos/"
                    + "reachability-metadata.json"));

    assertThat(metadata.path("reflection").values())
        .as(
            "Jackson binds records and enums by reflection,"
                + " which a native image opens only when listed;"
                + " the build tools, the Gradle plugin and the loop are outside the binary")
        .extracting(type -> type.path("type").asString())
        .containsExactlyInAnyOrderElementsOf(
            codeBase.mainClasses().stream()
                .filter(type -> type.isRecord() || type.isEnum())
                .map(JavaClass::getName)
                .filter(type -> !type.matches("dev\\.hodos\\.(buildtools|gradle|harness)\\..*"))
                .toList());
  }

  @Test
  void foreignMetadataHoldsTheIntegerDowncallOfTheTerminalProbe() {
    JsonNode metadata =
        mapper.readTree(
            codeBase.text(
                "cli/src/main/resources/META-INF/native-image/dev.hodos/hodos/"
                    + "reachability-metadata.json"));

    assertThat(metadata.path("foreign").path("downcalls"))
        .as("a native image links a libc call only when its signature is listed")
        .isEqualTo(mapper.readTree("[{\"returnType\": \"jint\", \"parameterTypes\": [\"jint\"]}]"));
  }
}
