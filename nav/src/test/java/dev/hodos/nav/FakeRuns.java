package dev.hodos.nav;

import dev.hodos.core.nav.Ran;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

final class FakeRuns implements Runs {

  @Override
  public void all(List<Supplier<Optional<Ran>>> jobs, Consumer<Optional<Ran>> done) {
    jobs.forEach(job -> done.accept(job.get()));
  }
}
