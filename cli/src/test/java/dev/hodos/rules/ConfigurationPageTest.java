package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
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

  @Test
  void everyKeyTheReaderAcceptsHasItsLineOnTheConfigurationPage() throws Exception {
    List<String> paths =
        new ConfigurationKeys(Class.forName("dev.hodos.adapter.config.ConfigurationReader$Keys"))
            .paths();
    String page = codeBase.text("docs/configuration.md").split("(?m)^```yaml\\n", 2)[1];
    Map<String, String> sections =
        Arrays.stream(page.split("(?m)^(?=[a-z])"))
            .collect(Collectors.toMap(section -> section.split(":", 2)[0], section -> section));

    assertThat(paths).isNotEmpty();
    assertThat(paths)
        .allSatisfy(path ->
            assertThat(sections.getOrDefault(path.split("\\.", 2)[0], ""))
                .as("line of key %s", path)
                .containsPattern(
                    Pattern.compile(
                        "(?m)(^|[\\s{,.])"
                            + Pattern.quote(path.substring(path.lastIndexOf('.') + 1))
                            + ":")));
  }
}
