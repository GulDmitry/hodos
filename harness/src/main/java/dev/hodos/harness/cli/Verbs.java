package dev.hodos.harness.cli;

import dev.hodos.harness.agent.BriefVerb;
import dev.hodos.harness.agent.IssuesVerb;
import dev.hodos.harness.agent.ReportsVerb;
import dev.hodos.harness.agent.SpawnVerb;
import dev.hodos.harness.board.MeasureVerb;
import dev.hodos.harness.board.ReadyVerb;
import dev.hodos.harness.budget.LimitsVerb;
import dev.hodos.harness.budget.RefusedVerb;
import dev.hodos.harness.gate.CommitGateVerb;
import dev.hodos.harness.gate.GateVerb;
import dev.hodos.harness.gate.MergeVerb;
import dev.hodos.harness.gate.SquashVerb;
import dev.hodos.harness.launch.FreeSlotsVerb;
import dev.hodos.harness.launch.MayLaunchVerb;
import dev.hodos.harness.launch.PaceVerb;
import dev.hodos.harness.launch.SlotsVerb;
import dev.hodos.harness.run.DaemonThreads;
import dev.hodos.harness.run.Sessions;
import dev.hodos.harness.run.StopAllVerb;
import dev.hodos.harness.session.ContextVerb;
import dev.hodos.harness.session.DoneVerb;
import dev.hodos.harness.session.HandoffVerb;
import dev.hodos.harness.session.TickVerb;
import dev.hodos.harness.verb.Loop;
import dev.hodos.harness.verb.Terminal;
import picocli.CommandLine;

// Every verb is built from the one Loop, so a stream fills its own verb's class and never this
// list.
final class Verbs {

  private final Loop loop;

  Verbs(Loop loop) {
    this.loop = loop;
  }

  CommandLine commandLine() {
    Terminal terminal = loop.context().terminal();
    Sessions sessions = new Sessions(loop, new DaemonThreads());
    CommandLine line =
        new CommandLine(new RootCommand(terminal))
            .addSubcommand("todo", new ModeCommand("todo", sessions, terminal))
            .addSubcommand("support", new ModeCommand("support", sessions, terminal))
            .addSubcommand(new HelpCommand(terminal))
            .addSubcommand(new VersionCommand(terminal))
            .addSubcommand(new CompletionCommand(terminal));
    for (Object verb :
        new Object[] {
          new PaceVerb(loop),
          new SlotsVerb(loop),
          new FreeSlotsVerb(loop),
          new HandoffVerb(loop),
          new GateVerb(loop),
          new CommitGateVerb(loop),
          new MergeVerb(loop),
          new SquashVerb(loop),
          new DoneVerb(loop),
          new ContextVerb(loop),
          new TickVerb(loop),
          new MayLaunchVerb(loop),
          new SpawnVerb(loop),
          new BriefVerb(loop),
          new ReadyVerb(loop),
          new MeasureVerb(loop),
          new ReportsVerb(loop),
          new IssuesVerb(loop),
          new LimitsVerb(loop),
          new RefusedVerb(loop),
          new StopAllVerb(loop)
        }) {
      line.addSubcommand(verb);
    }
    return line.setOut(terminal.out())
        .setErr(terminal.err())
        .setParameterExceptionHandler(new UsageError(terminal));
  }
}
