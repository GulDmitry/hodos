package dev.hodos.adapter.appindex;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.appindex.AppIndex;
import dev.hodos.core.appindex.Binding;
import dev.hodos.core.appindex.Card;
import dev.hodos.core.appindex.Effect;
import dev.hodos.core.appindex.Step;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AppIndexFolderTest {

  private final AppIndex index =
      new AppIndex(
          List.of(
              new Card(
                  "shop#requirement:an-order-is-placed",
                  "An order is placed",
                  List.of("the cart holds an item"),
                  List.of(
                      new Step(
                          Binding.OPERATION,
                          "#operation:POST /orders",
                          "POST /orders",
                          Optional.of("#ui-state:order-placed"),
                          Optional.of("/orders/done"),
                          Effect.WRITE,
                          "the buyer places the cart",
                          "the order is placed"),
                      new Step(
                          Binding.ROUTE,
                          "#ui-state:cart-empty",
                          "/cart",
                          Optional.empty(),
                          Optional.empty(),
                          Effect.WRITE,
                          "the buyer opens the cart",
                          "it is empty")),
                  List.of("states.md#state:placed"))));

  @TempDir Path first;
  @TempDir Path second;

  @Test
  void appIndexWrittenTwiceIsByteEqual() throws IOException {
    new AppIndexFolder(first).write(index);
    new AppIndexFolder(first).write(index);
    new AppIndexFolder(second).write(index);

    try (Stream<Path> files = Files.walk(first)) {
      for (Path file : files.filter(Files::isRegularFile).toList()) {
        assertThat(Files.readAllBytes(second.resolve(first.relativize(file))))
            .isEqualTo(Files.readAllBytes(file));
      }
    }
    assertThat(first.resolve("cards").resolve("shop-requirement-an-order-is-placed.md")).exists();
  }

  @Test
  void storedAppIndexReadsBackEveryStepsNodeId() {
    new AppIndexFolder(first).write(index);

    assertThat(new AppIndexFolder(first).read()).contains(index);
  }
}
