package dev.hodos.buildtools;

import java.util.Optional;

@FunctionalInterface
interface TestRun {

  Optional<String> once(String testClass);
}
