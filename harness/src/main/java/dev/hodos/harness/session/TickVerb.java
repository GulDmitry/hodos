package dev.hodos.harness.session;

import dev.hodos.harness.board.OpenTasks;
import dev.hodos.harness.seam.BudgetReading;
import dev.hodos.harness.verb.Loop;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;

// One bookkeeping call per wakeup or piece, at most 15 lines: the agents give way first.
@Command(name = "--tick", aliases = "-t")
public final class TickVerb implements Callable<Integer> {

  private static final int LINES = 15;
  private static final int TASKS = 5;

  private final Loop loop;

  public TickVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    BudgetReading budget = loop.budget().read();
    List<String> head = new ArrayList<>(List.of(budget.line(), "budget_exit=" + budget.exit()));
    new LoopSession(loop).transcript().ifPresent(each -> head.add(new ContextLine(loop).of(each)));
    List<String> tasks = new OpenTasks(loop.context()).first(TASKS);
    PrintWriter out = loop.context().terminal().out();
    head.forEach(out::println);
    loop.agents().live().stream()
        .limit(Math.max(0, LINES - head.size() - tasks.size()))
        .forEach(out::println);
    tasks.forEach(out::println);
    out.flush();
    return budget.exit();
  }
}
