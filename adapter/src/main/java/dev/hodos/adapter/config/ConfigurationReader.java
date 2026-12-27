package dev.hodos.adapter.config;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import dev.hodos.adapter.profile.Profiles;
import dev.hodos.adapter.profile.load.ProfileLoader;
import dev.hodos.adapter.yaml.StrictYaml;
import dev.hodos.core.config.Advisory;
import dev.hodos.core.config.Budgets;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.CorpusSettings;
import dev.hodos.core.config.Exemption;
import dev.hodos.core.config.GateSettings;
import dev.hodos.core.config.Gating;
import dev.hodos.core.config.Navigation;
import dev.hodos.core.config.Reach;
import dev.hodos.core.config.Wording;
import dev.hodos.core.profile.ProfileDefaults;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DatabindException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.exc.UnrecognizedPropertyException;

public final class ConfigurationReader {

  private static final String FILE = "hodos.yml";
  private static final Budgets BUDGETS = new Budgets(500, 1200, 40);
  private static final Keys NONE =
      new Keys(
          null,
          new ReachKeys(null, null, null, null, null, null),
          new BudgetKeys(null, null, null),
          new DisclosureKeys(null, null, null),
          new LayerKeys(null, null, null, null, null),
          new NavigationKeys(null, null, null, null, null, null),
          new WordingKeys(null),
          new SectionKeys(null, null, null, null, null, null));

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
    String profile =
        Optional.ofNullable(keys.profile())
            .orElseGet(() ->
                keys.sections().org() == null
                    ? profiles.defaultName()
                    : profiles.organizationName());
    ProfileDefaults defaults =
        keys.reach().roots() == null
                || keys.sections().exempt() == null
                || !keys.wording().complete()
            ? loader.defaults("profile `" + profile + "`", profiles.text(profile, root))
            : new ProfileDefaults(List.of(), List.of(), Wording.none());
    defaults
        .exempt()
        .forEach(exemption ->
            known("profile `" + profile + "`", exemption.path(), exemption.gates(), gates));
    EnumsKey enums = keys.layers().enums();
    return new Configuration(
        profile,
        new Reach(
            Optional.ofNullable(keys.reach().roots())
                .orElseGet(
                    () -> defaults.roots().isEmpty() ? List.of("README.md") : defaults.roots()),
            Optional.ofNullable(keys.reach().siteRoot()),
            Optional.ofNullable(keys.reach().siteUrls()).orElse(List.of()),
            Optional.ofNullable(keys.reach().index()).orElse(List.of()),
            Optional.ofNullable(keys.reach().navigability())
                .orElseGet(() -> new NavigabilityKey(null))
                .read(file),
            summaries(keys.reach().indexSummaries(), file)),
        Optional.ofNullable(keys.sections().exempt())
            .map(written -> written.stream().map(exemption -> exemption.read(file, gates)).toList())
            .orElse(defaults.exempt()),
        new Budgets(
            budget(keys.budgets().pageLines(), BUDGETS.pageLines(), "page-lines", file),
            budget(keys.budgets().nodeChars(), BUDGETS.nodeChars(), "node-chars", file),
            budget(
                keys.budgets().sentenceWords(), BUDGETS.sentenceWords(), "sentence-words", file)),
        keys.disclosure().read(),
        Optional.ofNullable(keys.sections().caps()).orElse(CapsKey.NONE).read(file),
        LayersKey.read(
            keys.layers().code(),
            keys.layers().layers(),
            keys.layers().rules(),
            keys.layers().locales(),
            enums == null ? null : enums.catalogs(),
            file),
        new GateSettings(
            navigation(keys.navigation(), file),
            keys.wording().read(defaults.wording()),
            Optional.ofNullable(keys.sections().commands())
                .orElseGet(() -> new CommandsKey(null))
                .read(file),
            gating(keys.sections(), file),
            Optional.ofNullable(keys.sections().appIndex())
                .orElseGet(() -> new AppIndexKey(null, null, null))
                .read(file),
            Optional.ofNullable(keys.sections().org())
                .orElseGet(() -> new OrgKey(null, null, null, null, null))
                .read(file)));
  }

  private static Gating gating(SectionKeys sections, Path file) {
    List<String> written = Optional.ofNullable(sections.gating()).orElse(List.of());
    written.stream()
        .filter(gate -> !Gating.advisory().contains(gate))
        .findFirst()
        .ifPresent(gate -> {
          throw new ConfigurationException(
              file + ": key `gating` names `" + gate + "`, none of " + Gating.advisory());
        });
    return new Gating(written);
  }

  private static String summaries(@Nullable String written, Path file) {
    if (written != null && written.isBlank()) {
      throw new ConfigurationException(file + ": key `index-summaries` holds no path");
    }
    return Optional.ofNullable(written).orElse(Reach.SUMMARIES);
  }

  private static Navigation navigation(NavigationKeys keys, Path file) {
    NavKeys nav =
        Optional.ofNullable(keys.nav())
            .orElseGet(() -> new NavKeys(null, null, null, null, null, null, null, null));
    return new Navigation(
        nav.limits(file),
        Optional.ofNullable(keys.model()).map(model -> model.read(file, "model")),
        Optional.ofNullable(keys.embedding()).map(embedding -> embedding.read(file, "embedding")),
        new CorpusSettings(
            Optional.ofNullable(keys.corpus()).map(CorpusKey::privateCorpus).orElse(false),
            Optional.ofNullable(nav.concernIds())),
        nav.arms(file),
        nav.seeds(file),
        nav.spending(file),
        new Advisory(
            Optional.ofNullable(keys.meaning()).orElseGet(() -> new MeaningKey(null)).read(file),
            Optional.ofNullable(keys.proof())
                .orElseGet(() -> new ProofKey(null, null))
                .read(file)));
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

  static int budget(@Nullable Integer written, int fallback, String key, Path file) {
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
    List<String> owners =
        e.getPath().stream()
            .map(JacksonException.Reference::getPropertyName)
            .filter(Objects::nonNull)
            .filter(name -> !name.equals(e.getPropertyName()))
            .toList();
    boolean old = "gating".equals(e.getPropertyName()) && !owners.isEmpty();
    if (old || "drift".equals(e.getPropertyName())) {
      return new ConfigurationException(
          file
              + ": key `"
              + Stream.concat(owners.stream(), Stream.of(e.getPropertyName()))
                  .collect(Collectors.joining("."))
              + "` is no key; the top-level key `gating` lists the gates",
          e);
    }
    return new ConfigurationException(
        file
            + ": key `"
            + e.getPropertyName()
            + "` is not one hodos knows; it knows: "
            + String.join(", ", yaml.tree(NONE).propertyNames().stream().sorted().toList()),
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
      @JsonUnwrapped BudgetKeys budgets,
      @JsonUnwrapped DisclosureKeys disclosure,
      @JsonUnwrapped LayerKeys layers,
      @JsonUnwrapped NavigationKeys navigation,
      @JsonUnwrapped WordingKeys wording,
      @JsonUnwrapped SectionKeys sections) {}

  private record SectionKeys(
      @Nullable List<ExemptKey> exempt,
      @Nullable CapsKey caps,
      @Nullable CommandsKey commands,
      @Nullable AppIndexKey appIndex,
      @Nullable OrgKey org,
      @Nullable List<String> gating) {}

  private record LayerKeys(
      @Nullable CodeKey code,
      @Nullable Map<String, @Nullable List<String>> layers,
      @Nullable List<String> rules,
      @Nullable List<String> locales,
      @Nullable EnumsKey enums) {}

  private record EnumsKey(@Nullable Map<String, String> catalogs) {}

  private record NavigationKeys(
      @Nullable NavKeys nav,
      @Nullable ModelKey model,
      @Nullable ModelKey embedding,
      @Nullable CorpusKey corpus,
      @Nullable MeaningKey meaning,
      @Nullable ProofKey proof) {}

  private record CorpusKey(@JsonProperty("private") boolean privateCorpus) {}

  private record ReachKeys(
      @Nullable List<String> roots,
      @Nullable String siteRoot,
      @Nullable List<String> siteUrls,
      @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
          @Nullable List<String> index,
      @Nullable NavigabilityKey navigability,
      @Nullable String indexSummaries) {}

  private record BudgetKeys(
      @Nullable Integer pageLines, @Nullable Integer nodeChars, @Nullable Integer sentenceWords) {}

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
