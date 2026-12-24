package dev.hodos.adapter.nav;

import dev.hodos.adapter.yaml.StrictYaml;
import dev.hodos.core.nav.Case;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class CaseWriter {

  private final StrictYaml yaml = new StrictYaml();

  public int write(Path directory, List<Case> cases) {
    int written = 0;
    try {
      Files.createDirectories(directory);
      for (Case each : cases) {
        Path file = directory.resolve(each.id() + ".yml");
        if (!Files.exists(file)) {
          Files.writeString(file, text(each));
          written++;
        }
      }
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write the cases to " + directory, e);
    }
    return written;
  }

  private String text(Case each) {
    Map<String, Object> keys = new LinkedHashMap<>();
    keys.put("id", each.id());
    keys.put("task", each.task());
    keys.put("gold", each.gold());
    keys.put("class", each.caseClass().name().toLowerCase(Locale.ROOT));
    each.owes().ifPresent(owes -> keys.put("owes", owes));
    each.gap().ifPresent(gap -> keys.put("gap", gap));
    each.origin().corpus().ifPresent(corpus -> keys.put("corpus", corpus));
    each.origin().commit().ifPresent(commit -> keys.put("commit", commit));
    keys.put("draft", each.origin().draft());
    return yaml.write(yaml.tree(keys));
  }
}
