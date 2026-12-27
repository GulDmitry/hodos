package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClass;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.snakeyaml.engine.v2.api.Load;
import org.snakeyaml.engine.v2.api.LoadSettings;

@ExtendWith(SharedCodeBase.class)
class NativeMetadataTest {

  private final CodeBase codeBase;

  NativeMetadataTest(CodeBase codeBase) {
    this.codeBase = codeBase;
  }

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
                + " the build tools, the Gradle plugin and the loop are outside the binary")
        .extracting(type -> String.valueOf(((Map<?, ?>) type).get("type")))
        .containsExactlyInAnyOrderElementsOf(
            codeBase.mainClasses().stream()
                .filter(type -> type.isRecord() || type.isEnum())
                .map(JavaClass::getName)
                .filter(type -> !type.matches("dev\\.hodos\\.(buildtools|gradle|harness)\\..*"))
                .toList());
  }

  @Test
  void foreignMetadataHoldsTheIntegerDowncallOfTheTerminalProbe() {
    Map<?, ?> metadata =
        (Map<?, ?>)
            new Load(LoadSettings.builder().build())
                .loadFromString(
                    codeBase.text(
                        "cli/src/main/resources/META-INF/native-image/dev.hodos/hodos/"
                            + "reachability-metadata.json"));

    Map<?, ?> foreign = (Map<?, ?>) metadata.get("foreign");
    assertThat(foreign == null ? null : foreign.get("downcalls"))
        .as("a native image links a libc call only when its signature is listed")
        .isEqualTo(List.of(Map.of("returnType", "jint", "parameterTypes", List.of("jint"))));
  }
}
