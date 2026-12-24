package dev.hodos.adapter.config;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import dev.hodos.adapter.profile.Profiles;
import dev.hodos.adapter.profile.load.ProfileLoader;
import dev.hodos.adapter.yaml.StrictYaml;
import dev.hodos.core.config.Budgets;
import dev.hodos.core.config.Caps;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.Exemption;
import dev.hodos.core.config.Reach;
import dev.hodos.core.config.SourceCode;
import dev.hodos.core.profile.ProfileDefaults;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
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
  private static final Caps CAPS = new Caps(200, 8000, 2000, 2000, 2000, 2000, 5);
  private static final Keys NONE =
      new Keys(
          null,
          new ReachKeys(null, null, null),
          null,
          new BudgetKeys(null, null, null),
          null,
          null,
          null,
          null);

  private final StrictYaml yaml = new StrictYaml();
  private final ProfileLoader loader = new ProfileLoader();
  private final Profiles profiles;
  private final List<String> gates;

  public ConfigurationReader(Profiles profiles, List<String> gates) {
    this.profiles = profiles;
    this.gates = List.copyOf(gates);
  }

  public Configuration read(Path root) {
    Path file = root.resolve(FILE);
    Keys keys = (Files.exists(file) ? parse(file) : Optional.<Keys>empty()).orElse(NONE);
    String profile = Optional.ofNullable(keys.profile()).orElseGet(profiles::defaultName);
    ProfileDefaults defaults =
        keys.reach().roots() == null || keys.exempt() == null
            ? loader.defaults("profile `" + profile + "`", profiles.text(profile, root))
            : new ProfileDefaults(List.of(), List.of());
    defaults
        .exempt()
        .forEach(exemption ->
            known("profile `" + profile + "`", exemption.path(), exemption.gates(), gates));
    return new Configuration(
        profile,
        new Reach(
            Optional.ofNullable(keys.reach().roots())
                .orElseGet(
                    () -> defaults.roots().isEmpty() ? List.of("README.md") : defaults.roots()),
            Optional.ofNullable(keys.reach().siteRoot()),
            Optional.ofNullable(keys.reach().siteUrls()).orElse(List.of())),
        Optional.ofNullable(keys.exempt())
            .map(written -> written.stream().map(exemption -> exemption.read(file, gates)).toList())
            .orElse(defaults.exempt()),
        new Budgets(
            budget(keys.budgets().pageLines(), BUDGETS.pageLines(), "page-lines", file),
            budget(keys.budgets().nodeChars(), BUDGETS.nodeChars(), "node-chars", file),
            budget(
                keys.budgets().sentenceWords(), BUDGETS.sentenceWords(), "sentence-words", file)),
        Optional.ofNullable(keys.leakTerms()).orElse("leak-terms.local.txt"),
        Optional.ofNullable(keys.index()),
        Optional.ofNullable(keys.caps())
            .orElse(new CapsKey(null, null, null, null, null, null, null))
            .read(file),
        Optional.ofNullable(keys.code()).orElseGet(() -> new CodeKey(null, null, null)).read(file));
  }

  private static void known(String source, String path, List<String> named, List<String> known) {
    named.stream()
        .filter(gate -> !known.contains(gate))
        .findFirst()
        .ifPresent(gate -> {
          throw new ConfigurationException(
              source
                  + ": exemption `"
                  + path
                  + "` names the gate `"
                  + gate
                  + "`, not one hodos has; it has: "
                  + String.join(", ", known));
        });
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
      @JsonUnwrapped ReachKeys reach,
      @Nullable List<ExemptKey> exempt,
      @JsonUnwrapped BudgetKeys budgets,
      @Nullable String leakTerms,
      @Nullable String index,
      @Nullable CapsKey caps,
      @Nullable CodeKey code) {}

  private record ReachKeys(
      @Nullable List<String> roots, @Nullable String siteRoot, @Nullable List<String> siteUrls) {}

  private record BudgetKeys(
      @Nullable Integer pageLines, @Nullable Integer nodeChars, @Nullable Integer sentenceWords) {}

  private record CapsKey(
      @Nullable Integer summaryChars,
      @Nullable Integer flatIndexTokens,
      @Nullable Integer routeTokens,
      @Nullable Integer searchTokens,
      @Nullable Integer openTokens,
      @Nullable Integer neighboursTokens,
      @Nullable Integer routeCapabilities) {

    Caps read(Path file) {
      return new Caps(
          budget(summaryChars, CAPS.summaryChars(), "caps.summary-chars", file),
          budget(flatIndexTokens, CAPS.flatIndexTokens(), "caps.flat-index-tokens", file),
          budget(routeTokens, CAPS.routeTokens(), "caps.route-tokens", file),
          budget(searchTokens, CAPS.searchTokens(), "caps.search-tokens", file),
          budget(openTokens, CAPS.openTokens(), "caps.open-tokens", file),
          budget(neighboursTokens, CAPS.neighboursTokens(), "caps.neighbours-tokens", file),
          budget(routeCapabilities, CAPS.routeCapabilities(), "caps.route-capabilities", file));
    }
  }

  private record CodeKey(
      @Nullable List<String> sources,
      @Nullable Map<String, List<String>> governs,
      @Nullable List<SymbolKey> symbols) {

    SourceCode read(Path file) {
      SortedMap<String, String> exempt = new TreeMap<>();
      Optional.ofNullable(symbols)
          .orElse(List.of())
          .forEach(symbol -> {
            String word = Optional.ofNullable(symbol).map(SymbolKey::word).orElse("");
            if (word.isBlank()) {
              throw new ConfigurationException(file + ": a symbol exemption names no word");
            }
            exempt.put(word, symbol.reason(file));
          });
      SortedMap<String, List<String>> globs = new TreeMap<>();
      Optional.ofNullable(governs)
          .orElse(Map.of())
          .forEach((capability, each) -> globs.put(capability, globs(capability, each, file)));
      return new SourceCode(
          values(
              Optional.ofNullable(sources).orElse(List.of("src/main/java")), "code.sources", file),
          globs,
          exempt);
    }

    private static List<String> globs(String capability, @Nullable List<String> globs, Path file) {
      List<String> read = values(globs, "code.governs." + capability, file);
      read.forEach(glob -> {
        try {
          FileSystems.getDefault().getPathMatcher("glob:" + glob);
        } catch (PatternSyntaxException e) {
          throw new ConfigurationException(
              file + ": governs glob `" + glob + "` is no glob: " + e.getDescription(), e);
        }
      });
      return read;
    }

    private static List<String> values(@Nullable List<String> values, String key, Path file) {
      if (values == null) {
        throw new ConfigurationException(file + ": key `" + key + "` holds no value");
      }
      return List.copyOf(values);
    }
  }

  private record SymbolKey(@Nullable String word, @Nullable String reason) {

    String reason(Path file) {
      if (reason == null || reason.isBlank()) {
        throw new ConfigurationException(
            file + ": symbol exemption `" + word + "` names no reason");
      }
      return reason;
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
      known(file.toString(), path, named, known);
      return new Exemption(path, named, reason);
    }
  }
}
