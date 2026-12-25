package dev.hodos.harness.cli;

import dev.hodos.harness.verb.Terminal;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.Callable;
import org.jspecify.annotations.Nullable;
import picocli.AutoComplete;
import picocli.CommandLine.Command;
import picocli.CommandLine.ITypeConverter;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(name = "completion", aliases = "--completion")
final class CompletionCommand implements Callable<Integer> {

  private static final String ZSH_PREFIX =
      "autoload -U +X compinit && compinit\nautoload -U +X bashcompinit && bashcompinit\n";

  private final Terminal terminal;

  @Spec private @Nullable CommandSpec spec;

  @Parameters(index = "0", paramLabel = "bash|zsh", converter = ShellName.class)
  private @Nullable Shell shell;

  CompletionCommand(Terminal terminal) {
    this.terminal = terminal;
  }

  @Override
  public Integer call() {
    String script =
        AutoComplete.bash("hodos-loop", Objects.requireNonNull(spec).root().commandLine());
    terminal.out().print(Shell.ZSH == shell ? ZSH_PREFIX + script : script);
    terminal.out().flush();
    return 0;
  }

  enum Shell {
    BASH,
    ZSH
  }

  // The shell's name is lower case on the command line, as every shell names itself.
  static final class ShellName implements ITypeConverter<Shell> {
    private ShellName() {}

    @Override
    public Shell convert(String value) {
      return Shell.valueOf(value.toUpperCase(Locale.ROOT));
    }
  }
}
