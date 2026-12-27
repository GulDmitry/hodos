package dev.hodos.adapter.java;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.body.TypeDeclaration;
import dev.hodos.core.digest.Sha256;
import dev.hodos.core.port.Cache;
import java.util.List;
import java.util.Optional;

public final class DeclaredTypes {

  private static final int FIELDS = 3;

  private final Cache cache;
  private final String toolKey;
  private final JavaParser parser =
      new JavaParser(
          new ParserConfiguration().setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_25));

  public DeclaredTypes(Cache cache, String toolKey) {
    this.cache = cache;
    this.toolKey = toolKey;
  }

  public List<DeclaredType> of(String path, String text) {
    String key = String.join("\t", toolKey, "types", path, Sha256.of(text));
    return cache.read(key).flatMap(DeclaredTypes::stored).orElseGet(() -> parsed(key, text));
  }

  private synchronized List<DeclaredType> parsed(String key, String text) {
    List<DeclaredType> types =
        parser.parse(text).getResult().stream()
            .flatMap(unit -> unit.findAll(TypeDeclaration.class).stream())
            .map(DeclaredTypes::type)
            .toList();
    cache.write(key, String.join("", types.stream().map(DeclaredTypes::line).toList()));
    return types;
  }

  private static DeclaredType type(TypeDeclaration<?> type) {
    return type.getRange()
        .map(range -> new DeclaredType(type.getNameAsString(), range.begin.line, range.end.line))
        .orElse(new DeclaredType(type.getNameAsString(), 1, 1));
  }

  private static String line(DeclaredType type) {
    return type.name() + "\t" + type.first() + "\t" + type.last() + "\n";
  }

  private static Optional<List<DeclaredType>> stored(String payload) {
    try {
      return Optional.of(payload.lines().map(DeclaredTypes::storedType).toList());
    } catch (IllegalArgumentException _) {
      return Optional.empty();
    }
  }

  private static DeclaredType storedType(String line) {
    String[] fields = line.split("\t", -1);
    if (fields.length != FIELDS) {
      throw new IllegalArgumentException("No declared type: " + line);
    }
    return new DeclaredType(fields[0], Integer.parseInt(fields[1]), Integer.parseInt(fields[2]));
  }
}
