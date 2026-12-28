package dev.hodos.adapter.config;

import org.jspecify.annotations.Nullable;

record NavigationKeys(
    @Nullable NavKeys nav,
    @Nullable ModelKey model,
    @Nullable ModelKey embedding,
    @Nullable CorpusKey corpus,
    @Nullable MeaningKey meaning,
    @Nullable ProofKey proof) {}
