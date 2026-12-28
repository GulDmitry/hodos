package dev.hodos.adapter.diff;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.diff.DiffEntry;
import org.eclipse.jgit.patch.Patch;
import org.eclipse.jgit.patch.PatchApplier;

public final class UnifiedDiff {

  private final String text;

  public UnifiedDiff(String text) {
    this.text = text.endsWith("\n") ? text : text + "\n";
  }

  public List<String> paths() {
    return parsed()
        .map(patch ->
            patch.getFiles().stream()
                .flatMap(file -> Stream.of(file.getOldPath(), file.getNewPath()))
                .filter(path -> path != null && !DiffEntry.DEV_NULL.equals(path))
                .distinct()
                .sorted()
                .toList())
        .orElse(List.of());
  }

  public boolean applyTo(Path directory) {
    Optional<Patch> patch = parsed().filter(parsed -> !parsed.getFiles().isEmpty());
    if (patch.isEmpty()) {
      return false;
    }
    try (Git git = Git.init().setDirectory(directory.toFile()).call()) {
      return new PatchApplier(git.getRepository()).applyPatch(patch.get()).getErrors().isEmpty();
    } catch (GitAPIException e) {
      throw new IllegalStateException("Cannot prepare " + directory + " for a diff", e);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot apply a diff in " + directory, e);
    }
  }

  private Optional<Patch> parsed() {
    Patch patch = new Patch();
    try {
      patch.parse(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read a diff of " + text.length() + " characters", e);
    }
    return patch.getErrors().isEmpty() ? Optional.of(patch) : Optional.empty();
  }
}
