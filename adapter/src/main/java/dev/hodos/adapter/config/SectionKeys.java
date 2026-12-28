package dev.hodos.adapter.config;

import java.util.List;
import org.jspecify.annotations.Nullable;

record SectionKeys(
    @Nullable List<ExemptKey> exempt,
    @Nullable CapsKey caps,
    @Nullable CommandsKey commands,
    @Nullable AppIndexKey appIndex,
    @Nullable OrgKey org,
    @Nullable List<String> gating) {}
