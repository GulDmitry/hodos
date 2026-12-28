package dev.hodos.adapter.appindex;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import dev.hodos.core.appindex.AppIndex;
import dev.hodos.core.appindex.Binding;
import dev.hodos.core.appindex.Card;
import dev.hodos.core.appindex.CardFileCollision;
import dev.hodos.core.appindex.CardText;
import dev.hodos.core.appindex.Effect;
import dev.hodos.core.appindex.Step;
import dev.hodos.core.appindex.TaskLines;
import dev.hodos.core.appindex.UnreadableAppIndex;
import dev.hodos.core.port.AppIndexStore;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import tools.jackson.core.JacksonException;
import tools.jackson.core.util.DefaultIndenter;
import tools.jackson.core.util.DefaultPrettyPrinter;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

public final class AppIndexFolder implements AppIndexStore {

  public static final String JSON = "app-index.json";
  private static final String LINES = "app-index.md";
  private static final String CARDS = "cards";

  private final JsonMapper mapper =
      JsonMapper.builder()
          .enable(SerializationFeature.INDENT_OUTPUT)
          .enable(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY)
          .disable(MapperFeature.SORT_CREATOR_PROPERTIES_FIRST)
          .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
          .enable(DeserializationFeature.FAIL_ON_NULL_CREATOR_PROPERTIES)
          .defaultPrettyPrinter(
              new DefaultPrettyPrinter().withObjectIndenter(new DefaultIndenter("  ", "\n")))
          .build();
  private final Path folder;

  public AppIndexFolder(Path folder) {
    this.folder = folder;
  }

  public static String file(String id) {
    return id.replaceAll("[^A-Za-z0-9._-]+", "-") + ".md";
  }

  public Optional<String> card(String id) {
    Path card = folder.resolve(CARDS).resolve(file(id));
    try {
      return Files.isRegularFile(card) ? Optional.of(Files.readString(card)) : Optional.empty();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + card, e);
    }
  }

  public Optional<String> lines() {
    Path lines = folder.resolve(LINES);
    try {
      return Files.isRegularFile(lines) ? Optional.of(Files.readString(lines)) : Optional.empty();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + lines, e);
    }
  }

  @Override
  public Optional<AppIndex> read() {
    Path json = folder.resolve(JSON);
    if (!Files.isRegularFile(json)) {
      return Optional.empty();
    }
    try {
      Stored stored = stored(json);
      return Optional.of(new AppIndex(stored.cards().stream().map(StoredCard::card).toList()));
    } catch (JacksonException | IllegalArgumentException e) {
      throw new UnreadableAppIndex("Cannot parse " + json, e);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + json, e);
    }
  }

  private Stored stored(Path json) throws IOException {
    Stored stored = mapper.readValue(Files.readString(json), Stored.class);
    if (stored == null) {
      throw new IllegalArgumentException("the stored file holds null");
    }
    return stored;
  }

  @Override
  public void write(AppIndex index) {
    Map<String, String> owners = new HashMap<>();
    for (Card card : index.cards()) {
      String other = owners.put(file(card.id()), card.id());
      if (other != null) {
        throw new CardFileCollision(
            "cards `" + other + "` and `" + card.id() + "` share the file name " + file(card.id()));
      }
    }
    Path cards = folder.resolve(CARDS);
    try {
      Files.createDirectories(cards);
      try (Stream<Path> old = Files.list(cards)) {
        for (Path each : old.toList()) {
          Files.delete(each);
        }
      }
      for (Card card : index.cards()) {
        Files.writeString(cards.resolve(file(card.id())), CardText.render(card));
      }
      Files.writeString(folder.resolve(LINES), TaskLines.render(index));
      Files.writeString(
          folder.resolve(JSON),
          mapper.writeValueAsString(new Stored(index.cards().stream().map(StoredCard::of).toList()))
              + "\n");
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + folder, e);
    }
  }

  private record Stored(List<StoredCard> cards) {}

  private record StoredCard(
      String id,
      String title,
      String fingerprint,
      List<String> preconditions,
      List<StoredStep> steps,
      List<String> states) {

    static StoredCard of(Card card) {
      return new StoredCard(
          card.id(),
          card.title(),
          card.fingerprint(),
          card.preconditions(),
          card.steps().stream().map(StoredStep::of).toList(),
          card.states());
    }

    Card card() {
      return new Card(
          id, title, preconditions, steps.stream().map(StoredStep::step).toList(), states);
    }
  }

  private record StoredStep(
      String binding,
      String node,
      String target,
      String screen,
      String route,
      String effect,
      boolean confirm,
      @JsonUnwrapped Outcome outcome) {

    static StoredStep of(Step step) {
      return new StoredStep(
          step.binding().label(),
          step.node(),
          step.target(),
          step.screen().orElse(""),
          step.route().orElse(""),
          step.effect().label(),
          step.effect().confirmed(),
          new Outcome(step.when(), step.then()));
    }

    Step step() {
      return new Step(
          Binding.valueOf(binding.toUpperCase(Locale.ROOT)),
          node,
          target,
          Optional.of(screen).filter(each -> !each.isEmpty()),
          Optional.of(route).filter(each -> !each.isEmpty()),
          Effect.valueOf(effect.toUpperCase(Locale.ROOT)),
          outcome.when(),
          outcome.then());
    }

    private record Outcome(String when, String then) {}
  }
}
