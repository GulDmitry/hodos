package dev.hodos.core.nav;

import java.util.Optional;

public record Origin(Optional<String> corpus, Optional<String> commit, boolean draft) {}
