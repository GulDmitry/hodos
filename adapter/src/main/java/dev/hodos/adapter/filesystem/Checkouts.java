package dev.hodos.adapter.filesystem;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.org.Mount;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;

final class Checkouts {

  private Checkouts() {}

  static Optional<String> remote(Path root) {
    FileRepositoryBuilder builder = new FileRepositoryBuilder().findGitDir(root.toFile());
    if (builder.getGitDir() == null) {
      return Optional.empty();
    }
    try (Repository repository = builder.build()) {
      return Optional.ofNullable(repository.getConfig().getString("remote", "origin", "url"));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the remote of " + root, e);
    }
  }

  static void refuseSecondCheckouts(List<Mount> mounts) {
    for (int first = 0; first < mounts.size(); first++) {
      for (int second = first + 1; second < mounts.size(); second++) {
        Mount one = mounts.get(first);
        Mount other = mounts.get(second);
        if (sameCheckout(one, other)) {
          throw new ConfigurationException(
              "keys `org.mounts."
                  + one.id()
                  + "` and `org.mounts."
                  + other.id()
                  + "` mount two checkouts of one remote: "
                  + one.remote().get());
        }
      }
    }
  }

  private static boolean sameCheckout(Mount one, Mount other) {
    boolean sameRemote = one.remote().isPresent() && one.remote().equals(other.remote());
    boolean apart =
        one.module().isPresent()
            && other.module().isPresent()
            && !one.module().equals(other.module());
    return sameRemote && !apart;
  }
}
