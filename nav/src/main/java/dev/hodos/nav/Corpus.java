package dev.hodos.nav;

import dev.hodos.core.config.Caps;
import dev.hodos.core.index.Dense;
import dev.hodos.core.index.Index;
import dev.hodos.core.port.SpecTree;
import java.util.Optional;
import java.util.function.Supplier;

public record Corpus(
    String name,
    Index index,
    SpecTree tree,
    Caps caps,
    Optional<String> indexPage,
    Supplier<Dense> dense) {}
