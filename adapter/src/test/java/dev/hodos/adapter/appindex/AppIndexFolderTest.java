package dev.hodos.adapter.appindex;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.appindex.AppIndex;
import dev.hodos.core.appindex.Binding;
import dev.hodos.core.appindex.Card;
import dev.hodos.core.appindex.CardFileCollision;
import dev.hodos.core.appindex.Effect;
import dev.hodos.core.appindex.Step;
import dev.hodos.core.appindex.UnreadableAppIndex;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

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

  @TempDir private Path first;
  @TempDir private Path second;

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

  @ParameterizedTest
  @ValueSource(
      strings = {
        "{\"cards\": 7}",
        "{\"cards\": null}",
        "null",
        "{\"cards\": [{\"id\": \"a\", \"title\": \"A\", \"fingerprint\": \"f\","
            + " \"preconditions\": null, \"steps\": [], \"states\": []}]}"
      })
  void storedFileThatIsNoAppIndexIsRefusedAndNotReadAsNone(String stored) throws IOException {
    Files.writeString(first.resolve("app-index.json"), stored);

    assertThatThrownBy(() -> new AppIndexFolder(first).read())
        .isInstanceOf(UnreadableAppIndex.class);
  }

  @Test
  void aCardOfTheFolderIsReadByItsIdAndOneNeverWrittenIsNot() {
    AppIndexFolder folder = new AppIndexFolder(first);
    assertThat(folder.card("shop#requirement:an-order-is-placed")).isEmpty();
    assertThat(folder.lines()).isEmpty();

    folder.write(index);

    assertThat(folder.card("shop#requirement:an-order-is-placed"))
        .hasValueSatisfying(text -> assertThat(text).contains("An order is placed"));
    assertThat(folder.card("shop#requirement:gone")).isEmpty();
    assertThat(folder.lines()).hasValueSatisfying(text -> assertThat(text).isNotBlank());
  }

  @Test
  void writingAnotherAppIndexLeavesNoCardOfTheEarlierOne() {
    AppIndexFolder folder = new AppIndexFolder(first);
    folder.write(index);

    folder.write(new AppIndex(List.of()));

    assertThat(first.resolve("cards").resolve("shop-requirement-an-order-is-placed.md"))
        .doesNotExist();
  }

  @Test
  void twoCardsSharingTheFileNameRefuseTheWriteNamingBothAndLeaveTheFolderUnchanged() {
    AppIndexFolder folder = new AppIndexFolder(first);
    folder.write(index);
    Card held = index.cards().getFirst();
    Card alike =
        new Card("shop#requirement:an order is placed", "Other", List.of(), List.of(), List.of());

    assertThatThrownBy(() -> folder.write(new AppIndex(List.of(held, alike))))
        .isInstanceOf(CardFileCollision.class)
        .hasMessageContaining("shop#requirement:an-order-is-placed")
        .hasMessageContaining("shop#requirement:an order is placed");
    assertThat(folder.card(held.id())).isPresent();
  }
}
