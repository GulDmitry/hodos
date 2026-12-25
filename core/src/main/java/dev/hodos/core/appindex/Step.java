package dev.hodos.core.appindex;

import java.util.Optional;

public record Step(
    Binding binding,
    String node,
    String target,
    Optional<String> screen,
    Optional<String> route,
    Effect effect,
    String when,
    String then) {}
