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
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

public final class ClaudeCliModel implements Model {

  private static final int SHOWN = 300;

  private final ClaudeCliJson json = new ClaudeCliJson();
  private final ModelSettings settings;
  private final List<String> lookup;

  public ClaudeCliModel(ModelSettings settings, List<String> lookup) {
    this.settings = settings;
    this.lookup = List.copyOf(lookup);
  }

  @Override
  public Turn next(Conversation conversation, Duration within) {
    Optional<String> token = token(within);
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
                // No user or project settings: their hooks, memory and CLAUDE.md cost tokens a
                // call.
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
    token.ifPresent(value -> environment.put("CLAUDE_CODE_OAUTH_TOKEN", value));
    Answer answer = run(builder, json.prompt(conversation), within, token);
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
    Answer found =
        run(
            new ProcessBuilder(lookup).redirectError(ProcessBuilder.Redirect.DISCARD),
            "",
            within,
            Optional.empty());
    String value = found.output().strip();
    if (found.exit() != 0 || value.isEmpty()) {
      throw new ModelException(
          "the keychain item the key `model.keychain` names gave no value, exit " + found.exit());
    }
    return Optional.of(value);
  }

  private Answer run(
      ProcessBuilder builder, String input, Duration within, Optional<String> token) {
    Path output;
    try {
      output = Files.createTempFile("hodos-claude", ".json");
    } catch (IOException e) {
      throw failed("has no file for its answer: " + e.getMessage(), token);
    }
    try {
      Process process = builder.redirectOutput(output.toFile()).start();
      try (OutputStream stdin = process.getOutputStream()) {
        stdin.write(input.getBytes(StandardCharsets.UTF_8));
      } catch (IOException e) {
        // The child may exit before it reads its input; its exit code tells what happened.
      }
      if (!process.waitFor(within.toMillis(), TimeUnit.MILLISECONDS)) {
        process.descendants().forEach(ProcessHandle::destroyForcibly);
        process.destroyForcibly().waitFor();
        throw failed("gave no answer within " + within.toSeconds() + " s", token);
      }
      return new Answer(process.exitValue(), Files.readString(output, StandardCharsets.UTF_8));
    } catch (IOException e) {
      throw failed("could not run: " + e.getMessage(), token);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw failed("was interrupted", token);
    } finally {
      remove(output);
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
    String shown = token.map(value -> reason.replace(value, "<key>")).orElse(reason);
    return new ModelException(
        "the Claude CLI `"
            + settings.command().orElse("claude")
            + "` "
            + shown.substring(0, Math.min(shown.length(), SHOWN)));
  }

  private record Answer(int exit, String output) {}
}
