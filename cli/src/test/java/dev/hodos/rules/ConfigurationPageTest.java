package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SharedCodeBase.class)
class ConfigurationPageTest {

  private final CodeBase codeBase;

  ConfigurationPageTest(CodeBase codeBase) {
    this.codeBase = codeBase;
  }

  @Test
  void everyOrganizationKeyHasOneRowOnTheConfigurationPage() throws Exception {
    List<String> keys =
        Arrays.stream(Class.forName("dev.hodos.adapter.config.OrgKey").getRecordComponents())
            .map(RecordComponent::getName)
            .toList();
    String page = codeBase.text("docs/configuration.md");

    assertThat(keys).isNotEmpty();
    assertThat(keys)
        .allSatisfy(key ->
            assertThat(page)
                .as("row of org.%s", key)
                .containsPattern(Pattern.compile("(?m)^  " + Pattern.quote(key) + ":")));
  }

  @Test
  void everyMountKeyHasOneRowOnTheConfigurationPage() throws Exception {
    List<String> keys =
        Arrays.stream(
                Class.forName("dev.hodos.adapter.config.OrgKey$MountKey").getRecordComponents())
            .map(RecordComponent::getName)
            .toList();
    String page = codeBase.text("docs/configuration.md");

    assertThat(keys).isNotEmpty();
    assertThat(keys)
        .allSatisfy(key ->
            assertThat(page)
                .as("row of org.mounts.<id>.%s", key)
                .containsPattern(Pattern.compile("(?m)^      " + Pattern.quote(key) + ":")));
  }
}
