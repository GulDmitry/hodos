package dev.hodos.harness.session;

import dev.hodos.harness.verb.Context;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

// A mode's prompt: its own text and the hand-off rule, written to prompt.md; the first message of
// a session points at it and carries the owner's pending request once.
public final class LoopPrompt {

  private final Context context;

  public LoopPrompt(Context context) {
    this.context = context;
  }

  public Path write(String mode) {
    context.state().write("prompt.md", text(mode) + "\n" + text("handoff"));
    return context.state().file("prompt.md");
  }

  public String first(String mode) {
    String opening =
        "todo".equals(mode)
            ? "/loop Read "
                + context.state().file("prompt.md")
                + " and follow it: it is this loop's prompt. On a wakeup, read it again only if it"
                + " is no longer in your context."
            : context.state().read("prompt.md").orElse("");
    String pending =
        context
            .state()
            .read("pending")
            .map(request ->
                " The owner's request, carried over from the last session (your first reply"
                    + " answers each message in it, or names the backlog task that holds it,"
                    + " before any other work): "
                    + request)
            .orElse("");
    context.state().remove("pending");
    return opening + pending;
  }

  private String text(String name) {
    Path file = context.repository().resolve("harness/prompts").resolve(name + ".md");
    try {
      return Files.readString(file, StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }
}
