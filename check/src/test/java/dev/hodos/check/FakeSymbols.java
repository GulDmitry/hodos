package dev.hodos.check;

import dev.hodos.core.port.Symbols;
import java.util.Set;

record FakeSymbols(Set<String> symbols, Set<String> declared, Set<String> globs)
    implements Symbols {

  FakeSymbols {
    symbols = Set.copyOf(symbols);
    declared = Set.copyOf(declared);
    globs = Set.copyOf(globs);
  }

  @Override
  public boolean isSymbol(String word) {
    return symbols.contains(word);
  }

  @Override
  public boolean declares(String symbol) {
    return declared.contains(symbol);
  }

  @Override
  public boolean matches(String glob) {
    return globs.contains(glob);
  }
}
