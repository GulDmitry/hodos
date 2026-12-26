package dev.hodos.cli;

import dev.hodos.adapter.mcp.Limits;
import java.io.InputStreamReader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import picocli.CommandLine;

final class McpOwn {

  private McpOwn() {}

  public static void main(String[] args) {
    CommandLine hodos = Hodos.commandLine();
    hodos.parseArgs(args);
    StringWriter answers = new StringWriter();
    Objects.requireNonNull(hodos.getSubcommands().get("mcp"))
        .<McpCommand>getCommand()
        .server()
        .serve(new InputStreamReader(System.in, StandardCharsets.UTF_8), answers);
    List<String> failures = new Limits().failures(answers.toString().lines().toList());
    failures.forEach(System.out::println);
    System.exit(failures.isEmpty() ? 0 : 1);
  }
}
