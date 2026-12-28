package dev.hodos.core.config;

import java.util.Optional;

public record CorpusSettings(boolean privateCorpus, Optional<String> concernIds) {}
