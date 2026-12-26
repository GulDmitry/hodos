package dev.hodos.adapter.source;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.ObjectId;
import org.eclipse.jgit.transport.RefSpec;
import org.eclipse.jgit.transport.TagOpt;

/**
 * A git URL at a ref, checked out under a cache: a bare mirror, one folder per commit, and a {@code
 * HEAD} file naming the commit served, moved atomically so a reader never sees half a tree.
 */
public final class GitSource {

  private static final String POINTER = "HEAD";

  private final Path cache;

  public GitSource(Path cache) {
    this.cache = cache;
  }

  public boolean holds(String url, String ref) {
    return Files.exists(pathOf(url, ref).resolve(POINTER));
  }

  public Path served(String url, String ref) {
    Path folder = folderOf(url, ref);
    Path pointer = folder.resolve(POINTER);
    try {
      return Files.exists(pointer)
          ? folder.resolve(Files.readString(pointer).strip())
          : refresh(url, ref);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + pointer, e);
    }
  }

  public Path refresh(String url, String ref) {
    Path folder = folderOf(url, ref);
    try {
      String commit = fetched(url, ref, folder.resolve(".mirror"));
      Path served = folder.resolve(commit);
      if (!Files.exists(served)) {
        checkOut(folder, commit, served);
      }
      Path moving = Files.createTempFile(folder, ".head", "");
      Files.writeString(moving, commit + "\n");
      Files.move(
          moving,
          folder.resolve(POINTER),
          StandardCopyOption.ATOMIC_MOVE,
          StandardCopyOption.REPLACE_EXISTING);
      return served;
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot check out " + url + " at " + ref, e);
    } catch (GitAPIException e) {
      throw new IllegalStateException("Cannot fetch " + url, e);
    }
  }

  private static String fetched(String url, String ref, Path mirror)
      throws IOException, GitAPIException {
    try (Git git =
        Files.exists(mirror)
            ? Git.open(mirror.toFile())
            : Git.cloneRepository()
                .setURI(url)
                .setDirectory(mirror.toFile())
                .setBare(true)
                .setNoCheckout(true)
                .call()) {
      git.fetch()
          .setRefSpecs(new RefSpec("+refs/heads/*:refs/heads/*"))
          .setTagOpt(TagOpt.FETCH_TAGS)
          .call();
      ObjectId commit = git.getRepository().resolve(ref + "^{commit}");
      if (commit == null) {
        throw new IllegalArgumentException("The ref " + ref + " names no commit of " + url);
      }
      return commit.name();
    }
  }

  private static void checkOut(Path folder, String commit, Path served)
      throws IOException, GitAPIException {
    Path building = Files.createTempDirectory(folder, ".checkout");
    try (Git git =
        Git.cloneRepository()
            .setURI(folder.resolve(".mirror").toUri().toString())
            .setDirectory(building.toFile())
            .setNoCheckout(true)
            .call()) {
      git.checkout().setName(commit).call();
    }
    Files.move(building, served, StandardCopyOption.ATOMIC_MOVE);
  }

  private Path folderOf(String url, String ref) {
    try {
      return Files.createDirectories(pathOf(url, ref));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot create the cache " + cache, e);
    }
  }

  private Path pathOf(String url, String ref) {
    String algorithm = "SHA-256";
    try {
      byte[] hash =
          MessageDigest.getInstance(algorithm)
              .digest((url + "\n" + ref).getBytes(StandardCharsets.UTF_8));
      return cache.resolve(HexFormat.of().formatHex(hash, 0, 8));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("This JDK lacks " + algorithm, e);
    }
  }
}
