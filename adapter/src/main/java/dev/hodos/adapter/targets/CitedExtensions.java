package dev.hodos.adapter.targets;

import java.util.List;

public final class CitedExtensions {

  private CitedExtensions() {}

  public static List<String> all() {
    return List.of(
        "java", "kt", "kts", "groovy", "gradle", "py", "js", "jsx", "ts", "tsx", "go", "rs", "rb",
        "c", "h", "cc", "cpp", "hpp", "cs", "swift", "scala", "php", "sh", "sql", "xml", "yml",
        "yaml", "json", "toml", "md", "txt");
  }
}
