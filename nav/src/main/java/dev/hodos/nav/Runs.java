package dev.hodos.nav;

import dev.hodos.core.nav.Ran;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

@FunctionalInterface
public interface Runs {

  void all(List<Supplier<Optional<Ran>>> jobs, Consumer<Optional<Ran>> done);
}
