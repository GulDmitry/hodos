package dev.hodos.adapter.config;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import dev.hodos.adapter.profile.Profiles;
import dev.hodos.adapter.yaml.StrictYaml;
import dev.hodos.core.config.Budgets;
import dev.hodos.core.config.Caps;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.Exemption;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DatabindException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.exc.UnrecognizedPropertyException;

public final class ConfigurationReader {

  private static final String FILE = "hodos.yml";
  private static final Budgets BUDGETS = new Budgets(500, 1200, 40);
  private static final Caps CAPS = new Caps(200, 8000);
  private static final Keys NONE =
      new Keys(null, null, null, new BudgetKeys(null, null, null), null, null, null);

  private final StrictYaml yaml = new StrictYaml();
  private final Profiles profiles;
  private final List<String> gates;

  public ConfigurationReader(Profiles profiles, List<String> gates) {
    this.profiles = profiles;
    this.gates = List.copyOf(gates);
  }

  public Configuration read(Path root) {
    Path file = root.resolve(FILE);
    Keys keys = (Files.exists(file) ? parse(file) : Optional.<Keys>empty()).orElse(NONE);
    return new Configuration(
        Optional.ofNullable(keys.profile()).orElseGet(profiles::defaultName),
        Optional.ofNullable(keys.roots()).orElse(List.of("README.md")),
        Optional.ofNullable(keys.exempt()).orElse(List.of()).stream()
            .map(exemption -> exemption.read(file, gates))
            .toList(),
        new Budgets(
            budget(keys.budgets().pageLines(), BUDGETS.pageLines(), "page-lines", file),
            budget(keys.budgets().nodeChars(), BUDGETS.nodeChars(), "node-chars", file),
            budget(
                keys.budgets().sentenceWords(), BUDGETS.sentenceWords(), "sentence-words", file)),
        Optional.ofNullable(keys.leakTerms()).orElse("leak-terms.local.txt"),
        Optional.ofNullable(keys.index()),
        Optional.ofNullable(keys.caps()).orElse(new CapsKey(null, null)).read(file));
  }

  private static int budget(@Nullable Integer written, int fallback, String key, Path file) {
    int budget = Optional.ofNullable(written).orElse(fallback);
    if (budget <= 0) {
      throw new ConfigurationException(file + ": key `" + key + "` holds no positive number");
    }
    return budget;
  }

  private Optional<Keys> parse(Path file) {
    try {
      return bind(yaml.read(Files.readString(file)), file);
    } catch (UnrecognizedPropertyException e) {
      throw unknownKey(e, file);
    } catch (DatabindException e) {
      throw wrongShape(e, file);
    } catch (JacksonException e) {
      throw new ConfigurationException(file + ": " + e.getOriginalMessage(), e);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  private Optional<Keys> bind(JsonNode tree, Path file) {
    if (tree.isMissingNode() || tree.isNull()) {
      return Optional.empty();
    }
    tree.properties().stream()
        .filter(entry -> entry.getValue().isNull())
        .findFirst()
        .ifPresent(entry -> {
          throw new ConfigurationException(file + ": key `" + entry.getKey() + "` holds no value");
        });
    return Optional.of(yaml.bind(tree, Keys.class));
  }

  private ConfigurationException unknownKey(UnrecognizedPropertyException e, Path file) {
    return new ConfigurationException(
        file
            + ": key `"
            + e.getPropertyName()
            + "` is not one hodos knows; it knows: "
            + yaml.tree(NONE).propertyNames().stream().sorted().collect(Collectors.joining(", ")),
        e);
  }

  private static ConfigurationException wrongShape(DatabindException e, Path file) {
    return new ConfigurationException(
        file
            + e.getPath().stream()
                .findFirst()
                .map(
                    key -> ": key `" + key.getPropertyName() + "` holds a value of the wrong shape")
                .orElse(": holds no mapping of keys to values"),
        e);
  }

  private record Keys(
      @Nullable String profile,
      @Nullable List<String> roots,
      @Nullable List<ExemptKey> exempt,
      @JsonUnwrapped BudgetKeys budgets,
      @Nullable String leakTerms,
      @Nullable String index,
      @Nullable CapsKey caps) {}

  private record BudgetKeys(
      @Nullable Integer pageLines, @Nullable Integer nodeChars, @Nullable Integer sentenceWords) {}

  private record CapsKey(@Nullable Integer summaryChars, @Nullable Integer flatIndexTokens) {

    Caps read(Path file) {
      return new Caps(
          budget(summaryChars, CAPS.summaryChars(), "caps.summary-chars", file),
          budget(flatIndexTokens, CAPS.flatIndexTokens(), "caps.flat-index-tokens", file));
    }
  }

  private record ExemptKey(
      @Nullable String path, @Nullable List<String> gates, @Nullable String reason) {

    Exemption read(Path file, List<String> known) {
      if (path == null || path.isBlank()) {
        throw new ConfigurationException(file + ": an exemption names no path");
      }
      if (reason == null || reason.isBlank()) {
        throw new ConfigurationException(file + ": exemption `" + path + "` names no reason");
      }
      try {
        FileSystems.getDefault().getPathMatcher("glob:" + path);
      } catch (PatternSyntaxException e) {
        throw new ConfigurationException(
            file + ": exemption `" + path + "` is no glob: " + e.getDescription(), e);
      }
      List<String> named = Optional.ofNullable(gates).orElse(List.of());
      named.stream()
          .filter(gate -> !known.contains(gate))
          .findFirst()
          .ifPresent(gate -> {
            throw new ConfigurationException(
                file
                    + ": exemption `"
                    + path
                    + "` names the gate `"
                    + gate
                    + "`, not one hodos has; it has: "
                    + String.join(", ", known));
          });
      return new Exemption(path, named, reason);
    }
  }
}
