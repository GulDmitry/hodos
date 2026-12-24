package dev.hodos.core.config;

import java.util.Optional;

public record Navigation(NavLimits limits, Optional<ModelSettings> model, boolean privateCorpus) {}
