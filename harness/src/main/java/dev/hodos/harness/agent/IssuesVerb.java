package dev.hodos.harness.agent;

import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.Program;
import dev.hodos.harness.verb.Loop;
import dev.hodos.harness.verb.Terminal;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;

// gh finds the repository from the origin of the folder it runs in.
@Command(name = "--issues", aliases = "-I")
public final class IssuesVerb implements Callable<Integer> {

  private static final Duration LIMIT = Duration.ofSeconds(60);

  private final Loop loop;

  public IssuesVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    Outcome outcome =
        loop.context()
            .ports()
            .programs()
            .run(
                new Program(
                    List.of(
                        "gh",
                        "issue",
                        "list",
                        "--state",
                        "open",
                        "--json",
                        "number,title,url",
                        "-q",
                        ".[] | \"#\\(.number) \\(.title) \\(.url)\""),
                    loop.context().repository(),
                    Map.of(),
                    "",
                    LIMIT));
    Terminal terminal = loop.context().terminal();
    outcome.output().lines().filter(line -> !line.isBlank()).forEach(terminal.out()::println);
    terminal.err().print(outcome.error());
    terminal.out().flush();
    terminal.err().flush();
    return outcome.stopped() ? 1 : outcome.exit();
  }
}
