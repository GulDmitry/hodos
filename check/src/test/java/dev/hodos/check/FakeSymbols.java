package dev.hodos.check;

import dev.hodos.core.graph.Span;
import dev.hodos.core.port.Symbols;
import java.util.Map;
import java.util.Optional;

record FakeSymbols(Map<String, String> texts) implements Symbols {

  FakeSymbols {
    texts = Map.copyOf(texts);
  }

  @Override
  public boolean hasSourceRoot() {
    return true;
  }

  @Override
  public boolean isSymbol(String word) {
    return texts.containsKey(word);
  }

  @Override
  public Optional<Span> declaration(String symbol) {
    return Optional.ofNullable(texts.get(symbol)).map(_ -> new Span(symbol + ".java", 1, 1));
  }

  @Override
  public Optional<String> text(String symbol) {
    return Optional.ofNullable(texts.get(symbol));
  }

  @Override
  public boolean matches(String glob) {
    return false;
  }
}
