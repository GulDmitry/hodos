package dev.hodos.cli;

import dev.hodos.adapter.mcp.Limits;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.Reader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import picocli.CommandLine;

final class McpOwn {

  private McpOwn() {}

  public static void main(String[] args) {
    System.exit(
        run(
            args,
            new InputStreamReader(System.in, StandardCharsets.UTF_8),
            new PrintWriter(System.out, true, StandardCharsets.UTF_8)));
  }

  static int run(String[] args, Reader requests, PrintWriter out) {
    CommandLine hodos = Hodos.commandLine();
    hodos.parseArgs(args);
    StringWriter answers = new StringWriter();
    Objects.requireNonNull(hodos.getSubcommands().get("mcp"))
        .<McpCommand>getCommand()
        .server()
        .serve(requests, answers);
    List<String> failures = new Limits().failures(answers.toString().lines().toList());
    failures.forEach(out::println);
    return failures.isEmpty() ? 0 : 1;
  }
}
