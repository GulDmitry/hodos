package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class NavDraftCommandTest {

  @TempDir private Path root;

  @Test
  void unknownEdgeKindExitsTwoNamingIt() throws IOException {
    Files.createDirectories(root.resolve("tree"));
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute(
                "nav",
                "draft",
                root.resolve("cases").toString(),
                "--tree",
                root.resolve("tree").toString(),
                "--edges",
                "unheard");

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains("unheard");
  }
}
