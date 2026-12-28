package dev.hodos.harness.budget;

import dev.hodos.harness.verb.Loop;
import java.util.concurrent.Callable;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.ArgGroup;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "--limits")
public final class LimitsVerb implements Callable<Integer> {

  private final Loop loop;

  @ArgGroup(exclusive = true)
  private @Nullable Choice choice;

  public LimitsVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    Choice chosen = choice == null ? new Choice() : choice;
    return new Limits(loop.context())
        .run(chosen.mode(), chosen.argument())
        .printTo(loop.context().terminal().out());
  }

  static final class Choice {

    @Option(names = "--start", paramLabel = "N")
    private @Nullable String start;

    @Option(names = "--add", paramLabel = "N")
    private @Nullable String add;

    @Option(names = "--until", paramLabel = "P")
    private @Nullable String until;

    @Option(names = "--until-reset")
    private boolean untilReset;

    @Option(names = "--until-refused")
    private boolean untilRefused;

    @Option(names = "--budget")
    private boolean budget;

    @Option(names = "--battery")
    private boolean battery;

    LimitsMode mode() {
      if (start != null) {
        return LimitsMode.START;
      }
      if (add != null) {
        return LimitsMode.ADD;
      }
      if (until != null) {
        return LimitsMode.UNTIL;
      }
      if (untilReset) {
        return LimitsMode.UNTIL_RESET;
      }
      if (untilRefused) {
        return LimitsMode.UNTIL_REFUSED;
      }
      if (budget) {
        return LimitsMode.BUDGET;
      }
      return battery ? LimitsMode.BATTERY : LimitsMode.REPORT;
    }

    String argument() {
      if (start != null) {
        return start;
      }
      if (add != null) {
        return add;
      }
      return until == null ? "" : until;
    }
  }
}
