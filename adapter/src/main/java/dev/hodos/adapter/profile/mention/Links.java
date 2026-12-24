package dev.hodos.adapter.profile.mention;

import dev.hodos.adapter.profile.coverage.RuleCoverage;
import dev.hodos.adapter.profile.declare.Declared;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Resolver;
import dev.hodos.core.graph.Scope;
import dev.hodos.core.profile.Profile;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class Links {

  private final MentionScan mentions;
  private final FieldTables fields;
  private final RuleCoverage coverage;

  public Links(Profile profile) {
    mentions = new MentionScan(profile);
    fields = new FieldTables(profile);
    coverage = new RuleCoverage(profile);
  }

  public Linked link(Declared file, Resolver resolver, Map<String, String> prefixes) {
    MentionPlace place =
        new MentionPlace(
            file.chain().stream().findFirst().map(Scope::id).orElse(file.file().tree().file()),
            prefixes);
    Fielded fielded =
        fields.edges(file.file().tree(), file.ruled().built(), file.nodes(), resolver, place);
    Fragment resolved =
        resolver.resolve(
            mentions.references(file.file().tree(), file.nodes(), place).stream()
                .filter(reference -> !fielded.lines().contains(reference.span().firstLine()))
                .toList());
    Fragment mentioned =
        new Fragment(
            List.of(),
            resolved.edges().stream().map(mentions::dated).toList(),
            resolved.diagnostics());
    Set<String> fired =
        Stream.concat(
                Stream.concat(mentioned.edges().stream(), fielded.facts().edges().stream())
                    .flatMap(edge -> coverage.mentions(edge.text())),
                fielded.fired().stream())
            .collect(Collectors.toSet());
    return new Linked(
        new Fragment(
            List.of(),
            Stream.concat(mentioned.edges().stream(), fielded.facts().edges().stream()).toList(),
            Stream.concat(mentioned.diagnostics().stream(), fielded.facts().diagnostics().stream())
                .toList()),
        fired);
  }
}
