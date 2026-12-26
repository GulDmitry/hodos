package dev.hodos.harness.agent;

import dev.hodos.harness.board.TaskFile;
import dev.hodos.harness.verb.Context;
import dev.hodos.harness.verb.Loop;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.regex.Pattern;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

// Writes one file for a build agent and prints its path; exit 2 for a key, a task or a stream
// the task's plan does not hold.
@Command(name = "--brief", aliases = "-B")
public final class BriefVerb implements Callable<Integer> {

  private static final String VERB = "hodos-loop --brief: ";

  private final Loop loop;

  @Parameters(index = "0", paramLabel = "<task>")
  private String task = "";

  @Parameters(index = "1", paramLabel = "<stream>")
  private String stream = "";

  public BriefVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    Context context = loop.context();
    String key = task.toUpperCase(Locale.ROOT);
    if (!key.matches(Pattern.quote(context.config().taskPrefix()) + "-\\d+")) {
      return refuse("usage: hodos-loop --brief <task> <stream>");
    }
    Optional<TaskFile> file = TaskFile.find(context, key);
    if (file.isEmpty()) {
      return refuse("no task file for " + key + " in backlog/tasks");
    }
    Optional<String> text =
        new Brief(file.get(), context.repository().resolve("AGENTS.md")).of(key, stream);
    if (text.isEmpty()) {
      return refuse(key + " has no `Stream " + stream + ":` block in its plan");
    }
    Path target =
        context.state().file("briefs").resolve(key + "-" + stream.replaceAll("\\W", "_") + ".md");
    try {
      Files.createDirectories(target.getParent());
      Files.writeString(target, text.get());
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + target, e);
    }
    context.terminal().out().println(target);
    context.terminal().out().flush();
    return 0;
  }

  private int refuse(String reason) {
    loop.context().terminal().err().println(VERB + reason);
    loop.context().terminal().err().flush();
    return 2;
  }
}
