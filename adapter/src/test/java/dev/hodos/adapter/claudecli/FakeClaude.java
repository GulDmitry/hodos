package dev.hodos.adapter.claudecli;

import dev.hodos.core.config.ModelSettings;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.List;
import java.util.Optional;

final class FakeClaude {

  private final Path folder;

  FakeClaude(Path folder) {
    this.folder = folder;
  }

  Path answering(String envelope, int exit, int seconds) throws IOException {
    Files.writeString(folder.resolve("answer.json"), envelope, StandardCharsets.UTF_8);
    return script(
        "claude",
        "for a in \"$@\"; do printf '%s\\n' \"$a\"; done > \"$d/args\"\n"
            + "cat > \"$d/stdin\"\n"
            + "printf 'token=%s cap=%s' \"$CLAUDE_CODE_OAUTH_TOKEN\""
            + " \"$CLAUDE_CODE_MAX_OUTPUT_TOKENS\""
            + " > \"$d/env\"\n"
            + "sleep "
            + seconds
            + "\ncat \"$d/answer.json\"\nexit "
            + exit);
  }

  Path printing(String secret) throws IOException {
    return script("lookup", "printf '%s\\n' '" + secret + "'");
  }

  Path watching(String secret, Path temporary) throws IOException {
    return script(
        "lookup",
        "printf '%s\\n' '"
            + secret
            + "'\n"
            + "grep -l '"
            + secret
            + "' '"
            + temporary
            + "'/hodos-claude* > \"$d/seen\" 2>/dev/null\n"
            + "exit 0");
  }

  ModelSettings settings(Path command) {
    return new ModelSettings(
        "claude-cli",
        Optional.empty(),
        "claude-abc",
        false,
        Optional.empty(),
        Optional.of(command.toString()),
        Optional.empty());
  }

  List<String> arguments() throws IOException {
    return Files.readAllLines(folder.resolve("args"), StandardCharsets.UTF_8);
  }

  String read(String name) throws IOException {
    return Files.readString(folder.resolve(name), StandardCharsets.UTF_8);
  }

  private Path script(String name, String body) throws IOException {
    Path script = folder.resolve(name);
    Files.writeString(
        script, "#!/bin/sh\nd=\"$(dirname \"$0\")\"\n" + body + "\n", StandardCharsets.UTF_8);
    Files.setPosixFilePermissions(script, PosixFilePermissions.fromString("rwx------"));
    return script;
  }
}
