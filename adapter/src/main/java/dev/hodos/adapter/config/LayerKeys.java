package dev.hodos.adapter.config;

import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

record LayerKeys(
    @Nullable CodeKey code,
    @Nullable Map<String, @Nullable List<String>> layers,
    @Nullable List<String> rules,
    @Nullable List<String> locales,
    @Nullable EnumsKey enums) {}
