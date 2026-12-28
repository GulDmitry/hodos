package dev.hodos.cli.compose;

import dev.hodos.adapter.appindex.AppIndexFolder;
import dev.hodos.core.appindex.AppIndex;
import dev.hodos.core.page.Answer;
import dev.hodos.core.page.Capped;
import dev.hodos.core.page.Continuation;
import dev.hodos.core.port.Tasking;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public final class AppIndexTasks implements Tasking {

  private static final String TASKS = "tasks";
  private static final String CARD = "task";

  private final Supplier<Path> folder;
  private final int cap;

  public AppIndexTasks(Supplier<Path> folder, int cap) {
    this.folder = folder;
    this.cap = cap;
  }

  @Override
  public Answer tasks(Optional<String> continued) {
    String lines = new AppIndexFolder(folder.get()).lines().orElse("");
    String key = Integer.toHexString(lines.hashCode());
    Optional<Continuation> asked = continued.flatMap(Continuation::of);
    if (continued.isPresent()
        && asked.filter(each -> TASKS.equals(each.verb()) && key.equals(each.index())).isEmpty()) {
      return Answer.refused(
          "the continuation id is not one of `tasks` or the app index changed;"
              + " ask again without it");
    }
    return Answer.of(
        new Capped(cap)
            .part(lines, asked.orElseGet(() -> new Continuation(TASKS, List.of(), 0, key))));
  }

  @Override
  public Answer task(List<String> ids, Optional<String> continued) {
    AppIndexFolder cards = new AppIndexFolder(folder.get());
    AppIndex held = cards.read().orElseGet(() -> new AppIndex(List.of()));
    Optional<String> missing = ids.stream().filter(id -> held.card(id).isEmpty()).findFirst();
    if (missing.isPresent()) {
      return Answer.refused(
          "the app index holds no card `" + missing.get() + "`; `tasks` lists them");
    }
    String text =
        ids.stream().map(id -> cards.card(id).orElse("")).collect(Collectors.joining("\n"));
    String key = Integer.toHexString(text.hashCode());
    Optional<Continuation> asked = continued.flatMap(Continuation::of);
    if (continued.isPresent()
        && asked.filter(each -> each.refused(CARD, true, key).isEmpty()).isEmpty()) {
      return Answer.refused(
          "the continuation id is not one of `task` or the cards changed; ask again without it");
    }
    return Answer.of(
        new Capped(cap).part(text, asked.orElseGet(() -> new Continuation(CARD, ids, 0, key))));
  }
}
