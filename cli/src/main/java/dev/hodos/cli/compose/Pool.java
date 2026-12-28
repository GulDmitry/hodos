package dev.hodos.cli.compose;

import dev.hodos.core.port.Runs;
import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;
import java.util.function.Supplier;

// The bench's one thread pool: nav stays thread-free behind `Runs`. Its close() would wait for a
// hung run, so the hang guard ends the pool with shutdownNow().
@SuppressWarnings({"PMD.DoNotUseThreads", "PMD.CloseResource"})
public final class Pool implements Runs {

  private final int parallel;
  private final Duration guard;
  private final InstantSource clock;

  public Pool(int parallel, Duration guard, InstantSource clock) {
    this.parallel = parallel;
    this.guard = guard;
    this.clock = clock;
  }

  @Override
  public <T> void all(List<Supplier<Optional<T>>> jobs, Consumer<Optional<T>> done) {
    Instant deadline = clock.instant().plus(guard);
    ExecutorService pool = Executors.newFixedThreadPool(parallel);
    try {
      List<Future<Optional<T>>> started = jobs.stream().map(job -> pool.submit(job::get)).toList();
      for (int at = 0; at < started.size(); at++) {
        long left = Math.max(0, Duration.between(clock.instant(), deadline).toMillis());
        done.accept(awaited(started.get(at), left, at));
      }
    } finally {
      pool.shutdownNow();
    }
  }

  private <T> Optional<T> awaited(Future<Optional<T>> job, long left, int at) {
    try {
      return job.get(left, TimeUnit.MILLISECONDS);
    } catch (TimeoutException e) {
      throw new BenchException(
          "the bench passed its hang guard of " + guard.toMinutes() + " minutes at run " + at, e);
    } catch (ExecutionException e) {
      throw new BenchException("run " + at + " failed", e);
    } catch (InterruptedException e) {
      throw new BenchException("the bench was interrupted at run " + at, e);
    }
  }
}
