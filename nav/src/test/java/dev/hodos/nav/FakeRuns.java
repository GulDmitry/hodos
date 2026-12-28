package dev.hodos.nav;

import dev.hodos.core.port.Runs;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

final class FakeRuns implements Runs {

  @Override
  public <T> void all(List<Supplier<Optional<T>>> jobs, Consumer<Optional<T>> done) {
    jobs.forEach(job -> done.accept(job.get()));
  }
}
