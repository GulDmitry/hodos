package dev.hodos.cli.compose;

import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.Symbols;
import java.util.List;
import java.util.Optional;

public final class LanguageSymbols implements Symbols {

  private final List<Symbols> languages;

  public LanguageSymbols(Symbols first, Symbols second) {
    languages = List.of(first, second);
  }

  @Override
  public boolean hasSourceRoot() {
    return languages.stream().anyMatch(Symbols::hasSourceRoot);
  }

  @Override
  public boolean isSymbol(String word) {
    return languages.stream().anyMatch(each -> each.isSymbol(word));
  }

  @Override
  public Optional<Span> declaration(String symbol) {
    return languages.stream().flatMap(each -> each.declaration(symbol).stream()).findFirst();
  }

  @Override
  public Optional<String> text(String symbol) {
    return languages.stream().flatMap(each -> each.text(symbol).stream()).findFirst();
  }

  @Override
  public boolean matches(String glob) {
    return languages.stream().anyMatch(each -> each.matches(glob));
  }

  @Override
  public List<Diagnostic> unparsed() {
    return languages.stream().flatMap(each -> each.unparsed().stream()).toList();
  }
}
