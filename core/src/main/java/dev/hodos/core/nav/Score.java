package dev.hodos.core.nav;

public record Score(
    String caseId, boolean control, Ending ending, Accuracy accuracy, Effort effort) {}
