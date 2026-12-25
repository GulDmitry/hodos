package dev.hodos.cli;

import java.io.PrintWriter;
import java.util.concurrent.Callable;
import picocli.AutoComplete;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(
    name = "completion",
    mixinStandardHelpOptions = true,
    description =
        "Prints the script that completes hodos in bash or zsh; source it from the shell's startup"
            + " file.")
final class CompletionCommand implements Callable<Integer> {

  private static final String ZSH_PRELUDE =
      "autoload -U +X compinit && compinit\nautoload -U +X bashcompinit && bashcompinit\n";

  @Parameters(index = "0", paramLabel = "<shell>", description = "bash or zsh.")
  private CompletionShell shell;

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    String script = AutoComplete.bash("hodos", spec.root().commandLine());
    PrintWriter out = spec.commandLine().getOut();
    out.print(shell == CompletionShell.ZSH ? ZSH_PRELUDE + script : script);
    out.flush();
    return 0;
  }
}
