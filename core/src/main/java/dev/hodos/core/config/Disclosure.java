package dev.hodos.core.config;

/**
 * What a page must not disclose, the leak terms file, nor hide from its reader, and how the files
 * an agent loads first are linted.
 */
public record Disclosure(String leakTerms, Hidden hidden, AgentFiles agents) {}
