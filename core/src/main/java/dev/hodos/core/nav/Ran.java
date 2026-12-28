package dev.hodos.core.nav;

public record Ran(
    String corpus, int seed, Case asked, Transcript transcript, Score score, long seconds) {}
