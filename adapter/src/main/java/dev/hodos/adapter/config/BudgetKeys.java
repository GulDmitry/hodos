package dev.hodos.adapter.config;

import org.jspecify.annotations.Nullable;

record BudgetKeys(
    @Nullable Integer pageLines, @Nullable Integer nodeChars, @Nullable Integer sentenceWords) {}
