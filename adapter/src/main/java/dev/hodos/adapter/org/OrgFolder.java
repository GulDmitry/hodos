package dev.hodos.adapter.org;

import dev.hodos.core.org.render.Page;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Writes the generated pages under one folder. It touches a file only when its first line is the
 * generator's header, so a written file beside a generated one is never read as its own.
 */
public final class OrgFolder {

  private final Path out;

  public OrgFolder(Path out) {
    this.out = out.toAbsolutePath().normalize();
  }

  public Written write(List<Page> pages) {
    List<String> written = new ArrayList<>();
    List<String> kept = new ArrayList<>();
    for (Page page : pages) {
      Path target = target(page.path());
      if (Files.exists(target) && !generated(target)) {
        kept.add(page.path());
      } else {
        put(target, page.text());
        written.add(page.path());
      }
    }
    return new Written(written, kept, removeStale(pages));
  }

  private Path target(String path) {
    Path target = out.resolve(path).normalize();
    if (!target.startsWith(out)) {
      throw new IllegalArgumentException("A page path leaves the output folder: " + path);
    }
    return target;
  }

  private void put(Path target, String text) {
    try {
      byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
      if (Files.exists(target) && Arrays.equals(Files.readAllBytes(target), bytes)) {
        return;
      }
      Files.createDirectories(target.getParent());
      Files.write(target, bytes);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + target, e);
    }
  }

  private List<String> removeStale(List<Page> pages) {
    if (!Files.isDirectory(out)) {
      return List.of();
    }
    Set<String> planned = pages.stream().map(Page::path).collect(Collectors.toSet());
    List<String> removed = new ArrayList<>();
    try (Stream<Path> files = Files.walk(out)) {
      for (Path file : files.filter(Files::isRegularFile).sorted().toList()) {
        String name = out.relativize(file).toString().replace('\\', '/');
        if (name.endsWith(".md") && !planned.contains(name) && generated(file)) {
          Files.delete(file);
          removed.add(name);
        }
      }
      emptyFolders();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot clean " + out, e);
    }
    return removed;
  }

  private void emptyFolders() throws IOException {
    try (Stream<Path> folders = Files.walk(out)) {
      for (Path folder :
          folders
              .filter(Files::isDirectory)
              .filter(each -> !each.equals(out))
              .sorted(Comparator.reverseOrder())
              .toList()) {
        try (Stream<Path> held = Files.list(folder)) {
          if (held.findAny().isEmpty()) {
            Files.delete(folder);
          }
        }
      }
    }
  }

  private static boolean generated(Path file) {
    try (Stream<String> lines = Files.lines(file, StandardCharsets.UTF_8)) {
      return lines.findFirst().filter(Page::isGenerated).isPresent();
    } catch (IOException | UncheckedIOException _) {
      return false;
    }
  }

  /**
   * The paths a run wrote, left because a person wrote them, and removed because no fact holds
   * them.
   */
  public record Written(List<String> written, List<String> kept, List<String> removed) {}
}
