package dev.hodos.core.port;

import dev.hodos.core.page.Answer;

@FunctionalInterface
public interface Judging {

  Answer judged(String scope);
}
