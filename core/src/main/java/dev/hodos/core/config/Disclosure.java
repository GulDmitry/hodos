package dev.hodos.core.config;

/** What a page must not disclose, the leak terms file, nor hide from its reader. */
public record Disclosure(String leakTerms, Hidden hidden) {}
