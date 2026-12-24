package dev.hodos.adapter.mcp;

import dev.hodos.core.index.Answer;

@FunctionalInterface
public interface Judging {

  Answer judged(String scope);
}
