package dev.hodos.adapter.claudecli;

import dev.hodos.adapter.http.ModelEndpoint;
import dev.hodos.adapter.process.Program;
import dev.hodos.core.config.ModelSettings;
import dev.hodos.core.port.Conversation;
import dev.hodos.core.port.Model;
import dev.hodos.core.port.ModelException;
import dev.hodos.core.port.Turn;
import java.io.InterruptedIOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class ClaudeCliModel implements Model {

  private static final int SHOWN = 300;

  private final ClaudeCliJson json = new ClaudeCliJson();
  private final ClaudeCliSchema schema = new ClaudeCliSchema();
  private final ModelSettings settings;
  private final List<String> lookup;
  private final InstantSource clock;

  public ClaudeCliModel(ModelSettings settings, List<String> lookup, InstantSource clock) {
    this.settings = settings;
    this.lookup = List.copyOf(lookup);
    this.clock = clock;
  }

  @Override
  public Turn next(Conversation conversation, Duration within) {
    Map<String, String> environment = new HashMap<>();
    environment.put("CLAUDE_CODE_MAX_OUTPUT_TOKENS", String.valueOf(ModelEndpoint.OUTPUT_TOKENS));
    environment.put("CLAUDE_CODE_MAX_RETRIES", "2");
    environment.put("FORCE_PROMPT_CACHING_5M", "1");
    Instant started = clock.instant();
    Optional<String> token = token(within);
    token.ifPresent(value -> environment.put("CLAUDE_CODE_OAUTH_TOKEN", value));
    Duration left = within.minus(Duration.between(started, clock.instant()));
    if (left.isNegative() || left.isZero()) {
      throw failed("gave no answer within " + within.toSeconds() + " s", token);
    }
    Answer answer =
        run(
            command(conversation),
            new Program.Options(json.prompt(conversation), environment, true),
            new Limit(left, within),
            token);
    return json.turn(answer.output(), conversation)
        .orElseThrow(() ->
            failed(
                (answer.exit() == 0
                        ? "answered no object its schema asks for"
                        : "exited " + answer.exit())
                    + ": "
                    + json.failure(answer.output()),
                token));
  }

  private List<String> command(Conversation conversation) {
    return List.of(
        settings.command().orElse("claude"),
        "-p",
        "--model",
        settings.name(),
        "--output-format",
        "json",
        "--json-schema",
        schema.of(conversation),
        "--system-prompt",
        json.system(conversation),
        "--tools",
        "",
        "--permission-mode",
        "dontAsk",
        "--setting-sources",
        "",
        "--strict-mcp-config",
        "--mcp-config",
        "{\"mcpServers\":{}}",
        "--no-session-persistence",
        "--exclude-dynamic-system-prompt-sections",
        "--effort",
        "low");
  }

  private Optional<String> token(Duration within) {
    if (lookup.isEmpty()) {
      return Optional.empty();
    }
    Answer found;
    try {
      found =
          run(
              lookup,
              new Program.Options("", Map.of(), true),
              new Limit(within, within),
              Optional.empty());
    } catch (ModelException e) {
      throw new ModelException(
          "the keychain item the key `model.keychain` names could not be looked up with `"
              + lookup.getFirst()
              + "`",
          e);
    }
    String value = found.output().strip();
    if (found.exit() != 0 || value.isEmpty()) {
      throw new ModelException(
          "the keychain item the key `model.keychain` names gave no value, exit " + found.exit());
    }
    return Optional.of(value);
  }

  private Answer run(
      List<String> command, Program.Options options, Limit within, Optional<String> token) {
    try {
      Program.Run run =
          Program.command(command, within.left())
              .run(Path.of(System.getProperty("java.io.tmpdir")), List.of(), options)
              .orElseThrow();
      if (run.stopped()) {
        throw failed("gave no answer within " + within.total().toSeconds() + " s", token);
      }
      return new Answer(run.exit(), run.output());
    } catch (UncheckedIOException e) {
      throw failed(
          e.getCause() instanceof InterruptedIOException
              ? "was interrupted"
              : "could not run: " + e.getMessage(),
          token,
          e);
    }
  }

  private ModelException failed(String reason, Optional<String> token) {
    return new ModelException(message(reason, token));
  }

  private ModelException failed(String reason, Optional<String> token, Throwable cause) {
    return new ModelException(message(reason, token), cause);
  }

  private String message(String reason, Optional<String> token) {
    String shown = token.map(value -> reason.replace(value, "<key>")).orElse(reason);
    return "the Claude CLI `"
        + settings.command().orElse("claude")
        + "` "
        + shown.substring(0, Math.min(shown.length(), SHOWN));
  }

  private record Limit(Duration left, Duration total) {}

  private record Answer(int exit, String output) {}
}
