package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.nav.Conversation;
import dev.hodos.core.nav.Prompt;
import dev.hodos.core.port.Cache;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class KeptVerdictsTest {

  private static final class MapCache implements Cache {

    private final Map<String, String> kept = new HashMap<>();

    @Override
    public Optional<String> read(String key) {
      return Optional.ofNullable(kept.get(key));
    }

    @Override
    public void write(String key, String payload) {
      kept.put(key, payload);
    }

    @Override
    public void finish() {}
  }

  @Test
  void aSecondRunOverUnchangedTextCallsNoModel() {
    FakeModel model = new FakeModel("contradiction: both cannot hold");
    KeptVerdicts verdicts = new KeptVerdicts(model, new MapCache(), "m");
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
    KeptVerdicts verdicts = new KeptVerdicts(model, new MapCache(), "m");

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
    MapCache cache = new MapCache();
    Conversation pair = new Conversation("s", List.of(new Prompt("First a")), List.of());

    new KeptVerdicts(model, cache, "m").next(pair, Duration.ofMinutes(1));
    new KeptVerdicts(model, cache, "n").next(pair, Duration.ofMinutes(1));

    assertThat(model.asked()).hasSize(2);
  }
}
