package dev.hodos.adapter.config;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import org.jspecify.annotations.Nullable;

record Keys(
    @Nullable String profile,
    @JsonUnwrapped ReachKeys reach,
    @JsonUnwrapped BudgetKeys budgets,
    @JsonUnwrapped DisclosureKeys disclosure,
    @JsonUnwrapped LayerKeys layers,
    @JsonUnwrapped NavigationKeys navigation,
    @JsonUnwrapped WordingKeys wording,
    @JsonUnwrapped SectionKeys sections) {}
