package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;

class GateDeterminismTest {

  @Property(tries = 10, seed = "97")
  void whenOnePlantedTreeIsReadInAnyFileOrderThenEveryGateGivesByteIdenticalSarif(
      @ForAll long order) throws IOException {
    try (TestCacheTreeBuilder.Temporary first = TestCacheTreeBuilder.temporary();
        TestCacheTreeBuilder.Temporary second = TestCacheTreeBuilder.temporary()) {
      Path planted = new TestCacheTreeBuilder(first.root()).editable();
      List<Path> files;
      try (Stream<Path> walk = Files.walk(planted)) {
        files = new ArrayList<>(walk.filter(Files::isRegularFile).sorted().toList());
      }
      Collections.shuffle(files, new Random(order));
      for (Path file : files) {
        Path target = second.root().resolve(planted.relativize(file).toString());
        Files.createDirectories(target.getParent());
        Files.copy(file, target);
      }
      Files.createDirectories(second.root().resolve(".git"));

      List<String> logs =
          Stream.of(planted, second.root())
              .map(tree -> {
                StringWriter out = new StringWriter();
                Hodos.commandLine()
                    .setOut(new PrintWriter(out))
                    .setErr(new PrintWriter(new StringWriter()))
                    .execute("check", "--no-cache", "--format", "sarif", tree.toString());
                return out.toString();
              })
              .toList();

      assertThat(logs.get(0)).contains("\"results\"");
      assertThat(logs.get(1)).isEqualTo(logs.get(0));
    }
  }
}
