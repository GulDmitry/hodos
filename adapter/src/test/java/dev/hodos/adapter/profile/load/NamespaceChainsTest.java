package dev.hodos.adapter.profile.load;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.profile.ProfileException;
import org.junit.jupiter.api.Test;

class NamespaceChainsTest {

  @Test
  void namespaceDeclaredInScopeOutsideTheChainOfItsRulesRoleFailsNamingNamespaceAndRole() {
    assertThatThrownBy(() ->
            new ProfileLoader()
                .load(
                    "acme/profile.yml",
                    """
                    {profile: acme, version: 1, schema: hodos-profile/1,
                    files: [{id: part, glob: '*/*.md'}, {id: change, glob: 'changes/*.md'}],
                    scopes: {corpus: {}, change: {parent: corpus, from: file(change)}},
                    namespaces: {task: {declared-in: change, reach: corpus}},
                    nodes: [{kind: rule, in: part, select: heading, namespace: task}]}
                    """))
        .isInstanceOf(ProfileException.class)
        .hasMessage(
            "acme/profile.yml: /nodes/0/namespace: namespace `task` is declared in scope `change`,"
                + " which holds no file of role `part`");
  }
}
