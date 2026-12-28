package dev.hodos.harness.board;

import dev.hodos.harness.verb.Context;
import dev.hodos.harness.verb.Loop;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.regex.Pattern;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

// Compacts the task's notes in place, then lints its plan: exit 0 ready, 1 with one line a
// finding, 2 for a key or a task file that is not there.
@Command(name = "--ready", aliases = "-r")
public final class ReadyVerb implements Callable<Integer> {

  private static final String VERB = "hodos-loop --ready: ";

  private final Loop loop;

  @Parameters(index = "0", paramLabel = "<task>")
  private String task = "";

  public ReadyVerb(Loop loop) {
    this.loop = loop;
  }

  @Override
  public Integer call() {
    Context context = loop.context();
    String key = task.toUpperCase(Locale.ROOT);
    if (!key.matches(Pattern.quote(context.config().taskPrefix()) + "-\\d+")) {
      return say(2, VERB + "usage: hodos-loop --ready <task>");
    }
    Optional<TaskFile> file = TaskFile.find(context, key);
    if (file.isEmpty()) {
      return say(2, VERB + "no task file for " + key + " in backlog/tasks");
    }
    List<String> notes = file.get().notes();
    List<String> compacted = new NotesCompaction().compact(notes);
    if (compacted.size() != notes.size()) {
      file.get().replaceNotes(compacted);
    }
    List<String> findings = new Readiness().findings(file.get().section("PLAN"), compacted);
    List<String> report = new ArrayList<>();
    report.add("%s notes %d -> %d lines".formatted(key, notes.size(), compacted.size()));
    findings.forEach(finding -> report.add("not ready: " + finding));
    if (findings.isEmpty()) {
      report.add("ready");
    }
    return say(findings.isEmpty() ? 0 : 1, String.join("\n", report));
  }

  private int say(int exit, String text) {
    emit(exit == 2 ? loop.context().terminal().err() : loop.context().terminal().out(), text);
    return exit;
  }

  private static void emit(PrintWriter out, String text) {
    out.println(text);
    out.flush();
  }
}
