package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import picocli.CommandLine;

@ExtendWith(SharedCodeBase.class)
class CommandPagesTest {

  private final CodeBase codeBase;

  CommandPagesTest(CodeBase codeBase) {
    this.codeBase = codeBase;
  }

  @Test
  void everyTopLevelCommandHasOneReadmeRowAndOneUsageHeading() throws Exception {
    Method commandLine = Class.forName("dev.hodos.cli.Hodos").getDeclaredMethod("commandLine");
    commandLine.setAccessible(true);
    List<String> commands =
        ((CommandLine) commandLine.invoke(null))
            .getSubcommands().keySet().stream().filter(name -> !"help".equals(name)).toList();

    String readme = codeBase.text("README.md");
    String usage = codeBase.text("docs/usage.md");

    assertThat(commands).isNotEmpty();
    assertThat(commands)
        .allSatisfy(command ->
            assertThat(
                    readme
                        .lines()
                        .filter(
                            Pattern.compile(
                                    "^\\| [A-Za-z]+ \\| `" + Pattern.quote(command) + "` \\|.*")
                                .asMatchPredicate()))
                .as("README row of %s", command)
                .hasSize(1));
    assertThat(commands)
        .allSatisfy(command ->
            assertThat(
                    usage
                        .lines()
                        .filter(
                            Pattern.compile("^##+ .*`hodos " + Pattern.quote(command) + "[ `].*")
                                .asMatchPredicate()))
                .as("usage heading of %s", command)
                .hasSizeGreaterThanOrEqualTo(1));
  }
}
