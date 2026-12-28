package dev.hodos.core.port;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

@FunctionalInterface
public interface Runs {

  <T> void all(List<Supplier<Optional<T>>> jobs, Consumer<Optional<T>> done);
}
