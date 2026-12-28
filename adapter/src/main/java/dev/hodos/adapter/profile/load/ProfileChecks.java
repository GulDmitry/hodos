package dev.hodos.adapter.profile.load;

import dev.hodos.adapter.profile.lint.ProfileLint;
import dev.hodos.core.profile.Profile;
import dev.hodos.core.profile.ProfileException;
import java.util.List;
import java.util.stream.Collectors;
import tools.jackson.databind.JsonNode;

final class ProfileChecks {

  private final ProfileSchema schema = new ProfileSchema();
  private final ProfileLint lint = new ProfileLint();
  private final NamespaceChains chains = new NamespaceChains();

  Profile checked(JsonNode tree, String source) {
    refuse(schema.problems(tree), source);
    refuse(lint.problems(tree), source);
    Profile profile = ProfileBinding.profile(tree, source);
    refuse(chains.problems(profile), source);
    return profile;
  }

  private static void refuse(List<String> problems, String source) {
    if (!problems.isEmpty()) {
      throw new ProfileException(
          problems.stream()
              .map(problem -> source + ": " + problem)
              .collect(Collectors.joining("\n")));
    }
  }
}
