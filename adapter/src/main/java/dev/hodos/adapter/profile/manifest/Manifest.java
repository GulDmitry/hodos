package dev.hodos.adapter.profile.manifest;

import com.google.re2j.Pattern;
import dev.hodos.adapter.profile.load.Scopes;
import dev.hodos.adapter.yaml.StrictYaml;
import dev.hodos.core.profile.Namespace;
import dev.hodos.core.profile.NodeRule;
import dev.hodos.core.profile.Profile;
import dev.hodos.core.profile.ProfileException;
import dev.hodos.core.profile.ScopeRule;
import dev.hodos.core.profile.Source;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;

public final class Manifest {

  private static final int LONGEST_PROBE = 9;

  private final StrictYaml yaml = new StrictYaml();
  private final Profile profile;
  private final Scopes scopes;

  public Manifest(Profile profile) {
    this.profile = profile;
    scopes = new Scopes(profile);
  }

  public ManifestFacts read(String file, String role, String text) {
    JsonNode tree;
    try {
      tree = yaml.read(text);
    } catch (JacksonException e) {
      throw new ProfileException(file + ": " + e.getOriginalMessage(), e);
    }
    List<Prefix> prefixes =
        profile.namespaces().stream()
            .flatMap(namespace ->
                read(namespace.prefixes(), role).stream()
                    .flatMap(source -> prefixes(namespace, at(tree, source, file), file)))
            .toList();
    Map<String, String> aliases = new HashMap<>();
    for (ScopeRule rule : profile.scopes()) {
      Optional<Source> alias = read(rule.alias(), role);
      if (alias.isPresent()) {
        scopes
            .instance(rule.name(), file, role)
            .filter(_ -> !tree.at(alias.get().path()).isMissingNode())
            .ifPresent(scope -> aliases.put(scope, at(tree, alias.get(), file).asString()));
      }
    }
    return new ManifestFacts(prefixes, aliases);
  }

  private static Optional<Source> read(Optional<Source> source, String role) {
    return source.filter(each -> each.file().equals(role));
  }

  private Stream<Prefix> prefixes(Namespace namespace, JsonNode entries, String file) {
    List<JsonNode> each = entries.isArray() ? List.copyOf(entries.values()) : List.of(entries);
    return each.stream()
        .map(entry -> prefix(namespace.name(), entry, file))
        .map(prefix -> declared(prefix, file));
  }

  private static Prefix prefix(String namespace, JsonNode entry, String file) {
    if (entry.isString()) {
      return new Prefix(
          namespace,
          folder(file),
          entry.stringValue(),
          Optional.empty(),
          Optional.empty(),
          Optional.empty());
    }
    if (!entry.path("prefix").isString()) {
      throw new ProfileException(
          file + ": entry `" + entry + "` is neither a prefix nor a mapping with `prefix`");
    }
    return new Prefix(
        namespace,
        folder(file),
        entry.path("prefix").stringValue(),
        number(entry.path("from")),
        number(entry.path("to")),
        Optional.of(entry.path("file"))
            .filter(JsonNode::isString)
            .map(owner -> folder(file) + owner.stringValue()));
  }

  private Prefix declared(Prefix prefix, String file) {
    boolean declared =
        profile.nodes().stream()
            .filter(rule -> rule.namespace().filter(prefix.namespace()::equals).isPresent())
            .anyMatch(rule -> declares(rule, prefix.prefix()));
    if (!declared) {
      throw new ProfileException(
          file
              + ": prefix `"
              + prefix.prefix()
              + "` of namespace `"
              + prefix.namespace()
              + "` is declared by no node rule");
    }
    return prefix;
  }

  private static boolean declares(NodeRule rule, String prefix) {
    return Stream.of(rule.id().pattern(), rule.id().headingPattern(), rule.pattern())
        .flatMap(Optional::stream)
        .map(Pattern::compile)
        .allMatch(pattern ->
            IntStream.rangeClosed(1, LONGEST_PROBE)
                .mapToObj(digits -> prefix + "1".repeat(digits))
                .anyMatch(id -> pattern.matcher(id).find() || pattern.matcher(id + " x").find()));
  }

  private static JsonNode at(JsonNode tree, Source source, String file) {
    JsonNode found = tree.at(source.path());
    if (found.isMissingNode()) {
      throw new ProfileException(file + ": `" + source.path() + "` names nothing");
    }
    return found;
  }

  private static Optional<BigInteger> number(JsonNode value) {
    return value.isIntegralNumber() ? Optional.of(value.bigIntegerValue()) : Optional.empty();
  }

  private static String folder(String file) {
    return file.substring(0, file.lastIndexOf('/') + 1);
  }
}
