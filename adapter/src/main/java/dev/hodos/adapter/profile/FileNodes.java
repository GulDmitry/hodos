package dev.hodos.adapter.profile;

import dev.hodos.core.graph.Fragment;
import dev.hodos.core.profile.Profile;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

final class FileNodes {

  private final NodeRules rules;
  private final Scopes scopes;
  private final Hooks hooks;

  FileNodes(Profile profile, List<Hook> hooks) {
    rules = new NodeRules(profile);
    scopes = new Scopes(profile);
    this.hooks = new Hooks(hooks);
  }

  Declared declare(Roled file, Map<String, String> aliases) {
    Ruled ruled = rules.ruled(file.tree(), file.role());
    Fragment hooked = hooks.applied(file.tree(), file.role().id(), ruled.nodes());
    return new Declared(
        file,
        scopes.chain(file.tree().file(), file.role().id(), aliases),
        hooked.nodes(),
        rules.declarations(file.tree(), file.role(), ruled.built(), hooked.nodes()),
        new Fragment(
            List.of(),
            hooked.edges(),
            Stream.concat(ruled.unmatched().stream(), hooked.diagnostics().stream()).toList()),
        ruled);
  }
}
