package dev.hodos.harness.launch;

import dev.hodos.harness.verb.Loop;
import dev.hodos.harness.verb.Terminal;
import java.util.Optional;
import java.util.concurrent.Callable;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

@Command(name = "--pace", aliases = "-p")
public final class PaceVerb implements Callable<Integer> {

  private final Loop loop;

  @Parameters(arity = "0..1", paramLabel = "pace")
  private @Nullable String word;

  public PaceVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    Terminal terminal = loop.context().terminal();
    PaceFile file = new PaceFile(loop.context().state());
    if (word != null) {
      Optional<Pace> named = Pace.named(word);
      if (named.isEmpty()) {
        terminal.err().println("hodos-loop --pace: '" + word + "' is not balanced or turbo");
        terminal.err().flush();
        return 2;
      }
      file.write(named.get());
    }
    terminal.out().println(file.read().word());
    terminal.out().flush();
    return 0;
  }
}
