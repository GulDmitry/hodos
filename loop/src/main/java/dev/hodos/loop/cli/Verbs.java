package dev.hodos.loop.cli;

import dev.hodos.loop.agent.IssuesVerb;
import dev.hodos.loop.agent.ReportsVerb;
import dev.hodos.loop.agent.SpawnVerb;
import dev.hodos.loop.budget.LimitsVerb;
import dev.hodos.loop.budget.RefusedVerb;
import dev.hodos.loop.gate.CommitGateVerb;
import dev.hodos.loop.gate.GateVerb;
import dev.hodos.loop.launch.FreeSlotsVerb;
import dev.hodos.loop.launch.MayLaunchVerb;
import dev.hodos.loop.launch.PaceVerb;
import dev.hodos.loop.launch.SlotsVerb;
import dev.hodos.loop.run.DaemonThreads;
import dev.hodos.loop.run.Sessions;
import dev.hodos.loop.run.StopAllVerb;
import dev.hodos.loop.session.ContextVerb;
import dev.hodos.loop.session.DoneVerb;
import dev.hodos.loop.session.HandoffVerb;
import dev.hodos.loop.session.TickVerb;
import dev.hodos.loop.verb.Loop;
import dev.hodos.loop.verb.Terminal;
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
            .addSubcommand(new HelpCommand(terminal));
    for (Object verb :
        new Object[] {
          new PaceVerb(loop),
          new SlotsVerb(loop),
          new FreeSlotsVerb(loop),
          new HandoffVerb(loop),
          new GateVerb(loop),
          new CommitGateVerb(loop),
          new DoneVerb(loop),
          new ContextVerb(loop),
          new TickVerb(loop),
          new MayLaunchVerb(loop),
          new SpawnVerb(loop),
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
        .setParameterExceptionHandler((exception, arguments) -> new HelpText().usage(terminal));
  }
}
