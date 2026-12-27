package dev.hodos.adapter.claudecli;

import dev.hodos.adapter.http.ModelEndpoint;
import dev.hodos.core.config.ModelSettings;
import dev.hodos.core.nav.Conversation;
import dev.hodos.core.nav.ModelException;
import dev.hodos.core.nav.Turn;
import dev.hodos.core.port.Model;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

public final class ClaudeCliModel implements Model {

  private static final int SHOWN = 300;

  private final ClaudeCliJson json = new ClaudeCliJson();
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
    ProcessBuilder builder =
        new ProcessBuilder(
                settings.command().orElse("claude"),
                "-p",
                "--model",
                settings.name(),
                "--output-format",
                "json",
                "--json-schema",
                json.schema(conversation),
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
                "low")
            .directory(Path.of(System.getProperty("java.io.tmpdir")).toFile())
            .redirectError(ProcessBuilder.Redirect.DISCARD);
    Map<String, String> environment = builder.environment();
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
    Answer answer = run(builder, json.prompt(conversation), new Limit(left, within), token);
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

  private Optional<String> token(Duration within) {
    if (lookup.isEmpty()) {
      return Optional.empty();
    }
    Answer found = lookup(new Limit(within, within));
    String value = found.output().strip();
    if (found.exit() != 0 || value.isEmpty()) {
      throw new ModelException(
          "the keychain item the key `model.keychain` names gave no value, exit " + found.exit());
    }
    return Optional.of(value);
  }

  private Answer lookup(Limit within) {
    try {
      Process process =
          new ProcessBuilder(lookup).redirectError(ProcessBuilder.Redirect.DISCARD).start();
      feed(process, "");
      await(process, within, Optional.empty());
      return new Answer(
          process.exitValue(),
          new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8));
    } catch (IOException e) {
      throw failed("could not run: " + e.getMessage(), Optional.empty(), e);
    }
  }

  private Answer run(ProcessBuilder builder, String input, Limit within, Optional<String> token) {
    Path output = answerFile(token);
    try {
      return runInto(builder.redirectOutput(output.toFile()), input, within, token, output);
    } finally {
      remove(output);
    }
  }

  private Path answerFile(Optional<String> token) {
    try {
      return Files.createTempFile("hodos-claude", ".json");
    } catch (IOException e) {
      throw failed("has no file for its answer: " + e.getMessage(), token, e);
    }
  }

  private Answer runInto(
      ProcessBuilder builder, String input, Limit within, Optional<String> token, Path output) {
    try {
      Process process = builder.start();
      feed(process, input);
      await(process, within, token);
      return new Answer(process.exitValue(), Files.readString(output, StandardCharsets.UTF_8));
    } catch (IOException e) {
      throw failed("could not run: " + e.getMessage(), token, e);
    }
  }

  // Restoring the interrupt flag is the one way to honour a thread's interruption.
  @SuppressWarnings("PMD.DoNotUseThreads")
  private void await(Process process, Limit within, Optional<String> token) {
    try {
      if (!process.waitFor(within.left().toMillis(), TimeUnit.MILLISECONDS)) {
        process.descendants().forEach(ProcessHandle::destroyForcibly);
        process.destroyForcibly().waitFor();
        throw failed("gave no answer within " + within.total().toSeconds() + " s", token);
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw failed("was interrupted", token, e);
    }
  }

  // The child may exit before it reads its input; its exit code tells what happened.
  private static void feed(Process process, String input) {
    try (OutputStream stdin = process.getOutputStream()) {
      stdin.write(input.getBytes(StandardCharsets.UTF_8));
    } catch (IOException _) {
      return;
    }
  }

  private static void remove(Path output) {
    try {
      Files.deleteIfExists(output);
    } catch (IOException e) {
      throw new ModelException("cannot remove " + output, e);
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
