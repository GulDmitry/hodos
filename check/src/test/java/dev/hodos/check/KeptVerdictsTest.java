package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.port.Conversation;
import dev.hodos.core.port.Prompt;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

class KeptVerdictsTest {

  @Test
  void aSecondRunOverUnchangedTextCallsNoModel() {
    FakeModel model = new FakeModel("contradiction: both cannot hold");
    KeptVerdicts verdicts = new KeptVerdicts(model, new FakeMapCache(), "m");
    Conversation pair =
        new Conversation("s", List.of(new Prompt("First a\n\nSecond b")), List.of());

    String first = verdicts.next(pair, Duration.ofMinutes(1)).text();
    String second = verdicts.next(pair, Duration.ofMinutes(1)).text();

    assertThat(model.asked()).hasSize(1);
    assertThat(second).isEqualTo(first);
  }

  @Test
  void aPairWithOneChangedBodyIsAskedAgain() {
    FakeModel model = new FakeModel("none", "none");
    KeptVerdicts verdicts = new KeptVerdicts(model, new FakeMapCache(), "m");

    verdicts.next(
        new Conversation("s", List.of(new Prompt("First a\n\nSecond b")), List.of()),
        Duration.ofMinutes(1));
    verdicts.next(
        new Conversation("s", List.of(new Prompt("First a\n\nSecond c")), List.of()),
        Duration.ofMinutes(1));

    assertThat(model.asked()).hasSize(2);
  }

  @Test
  void anotherModelIsAskedAgain() {
    FakeModel model = new FakeModel("none", "none");
    FakeMapCache cache = new FakeMapCache();
    Conversation pair = new Conversation("s", List.of(new Prompt("First a")), List.of());

    new KeptVerdicts(model, cache, "m").next(pair, Duration.ofMinutes(1));
    new KeptVerdicts(model, cache, "n").next(pair, Duration.ofMinutes(1));

    assertThat(model.asked()).hasSize(2);
  }
}
