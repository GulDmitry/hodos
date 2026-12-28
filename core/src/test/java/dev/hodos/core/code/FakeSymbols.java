package dev.hodos.core.code;

import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.Symbols;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

record FakeSymbols(
    Set<String> symbols,
    Map<String, Span> declared,
    Set<String> globs,
    boolean hasSourceRoot,
    List<Diagnostic> unparsed)
    implements Symbols {

  FakeSymbols {
    symbols = Set.copyOf(symbols);
    declared = Map.copyOf(declared);
    globs = Set.copyOf(globs);
    unparsed = List.copyOf(unparsed);
  }

  FakeSymbols(
      Set<String> symbols, Map<String, Span> declared, Set<String> globs, boolean hasSourceRoot) {
    this(symbols, declared, globs, hasSourceRoot, List.of());
  }

  @Override
  public boolean isSymbol(String word) {
    return symbols.contains(word);
  }

  @Override
  public Optional<Span> declaration(String symbol) {
    return Optional.ofNullable(declared.get(symbol));
  }

  @Override
  public Optional<String> text(String symbol) {
    return declaration(symbol).map(String::valueOf);
  }

  @Override
  public boolean matches(String glob) {
    return globs.contains(glob);
  }
}
