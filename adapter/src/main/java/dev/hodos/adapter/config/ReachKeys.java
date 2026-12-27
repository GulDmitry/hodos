package dev.hodos.adapter.config;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.List;
import org.jspecify.annotations.Nullable;

record ReachKeys(
    @Nullable List<String> roots,
    @Nullable String siteRoot,
    @Nullable List<String> siteUrls,
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
        @Nullable List<String> index,
    @Nullable NavigabilityKey navigability,
    @Nullable String indexSummaries) {}
