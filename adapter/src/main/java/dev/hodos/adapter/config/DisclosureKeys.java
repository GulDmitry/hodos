package dev.hodos.adapter.config;

import dev.hodos.core.config.AgentFiles;
import dev.hodos.core.config.Disclosure;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

record DisclosureKeys(
    @Nullable String leakTerms, @Nullable HiddenKey hidden, @Nullable AgentsKey agents) {

  Disclosure read() {
    return new Disclosure(
        Optional.ofNullable(leakTerms).orElse("leak-terms.local.txt"),
        Optional.ofNullable(hidden).map(HiddenKey::read).orElseGet(HiddenKey::defaults),
        Optional.ofNullable(agents).map(AgentsKey::read).orElseGet(AgentFiles::defaults));
  }
}
