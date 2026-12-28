package dev.hodos.adapter.config;

import dev.hodos.core.config.Commands;
import dev.hodos.core.config.ConfigurationException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

record CommandsKey(@Nullable List<KnownKey> known) {

  Commands read(Path file) {
    return new Commands(
        Optional.ofNullable(known).orElse(List.of()).stream()
            .map(each -> Optional.ofNullable(each).orElseGet(() -> new KnownKey(null, null, null)))
            .map(each -> each.read(file))
            .toList());
  }

  private record KnownKey(
      @Nullable String runner, @Nullable String target, @Nullable String reason) {

    Commands.KnownTarget read(Path file) {
      if (runner == null || runner.isBlank() || target == null || target.isBlank()) {
        throw new ConfigurationException(
            file + ": a row of `commands.known` names no runner or no target");
      }
      if (reason == null || reason.isBlank()) {
        throw new ConfigurationException(
            file + ": known target `" + runner + " " + target + "` names no reason");
      }
      return new Commands.KnownTarget(runner, target, reason);
    }
  }
}
