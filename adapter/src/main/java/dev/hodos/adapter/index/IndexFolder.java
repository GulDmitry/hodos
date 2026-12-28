package dev.hodos.adapter.index;

import dev.hodos.core.index.Index;
import dev.hodos.core.index.IndexMeta;
import dev.hodos.core.index.IndexReads;
import dev.hodos.core.index.IndexStore;
import dev.hodos.core.index.Route;
import dev.hodos.core.index.Segment;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * A tree's index as a folder of key-sorted tables, read by lookup and never as a whole. The tables
 * are written by a streamed merge, so the same segments in any order give the same bytes.
 */
public final class IndexFolder implements IndexStore {

  private static final ReentrantLock IN_PROCESS = new ReentrantLock();

  private final Path folder;
  private final Optional<Path> legacy;
  private final FolderTables tables;

  /**
   * The index is the {@code index} folder of {@code state}, the folder of a tree's {@code .hodos}.
   */
  public IndexFolder(Path state) {
    this(state.resolve("index"), Optional.of(state.resolve("index.json")));
  }

  private IndexFolder(Path folder, Optional<Path> legacy) {
    this.folder = folder;
    this.legacy = legacy;
    this.tables = new FolderTables(folder);
  }

  /** An index kept in {@code folder}, which no tree's own index shares. */
  public static IndexFolder at(Path folder) {
    return new IndexFolder(folder, Optional.empty());
  }

  /**
   * Runs {@code work} while no other process writes this index: the lock is a file beside the
   * folder, which a write deletes and makes again.
   */
  // The in-process lock is the other half of the file lock: a lock on the same file from two
  // threads of one process throws. One lock for every folder, as a lock per path would need a
  // static map, which StaticStateTest forbids.
  public <T> T locked(Supplier<T> work) {
    Path lock = folder.resolveSibling(folder.getFileName() + ".lock");
    IN_PROCESS.lock();
    try {
      return underFileLock(lock, work);
    } finally {
      IN_PROCESS.unlock();
    }
  }

  private static <T> T underFileLock(Path lock, Supplier<T> work) {
    try {
      Files.createDirectories(lock.getParent());
      try (FileChannel channel =
          FileChannel.open(lock, StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
        channel.lock();
        return work.get();
      }
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot lock " + lock, e);
    }
  }

  /** The reads, or none while the folder holds no complete index. */
  public Optional<IndexReads> open() {
    return tables.complete() ? Optional.of(new FolderReads(tables)) : Optional.empty();
  }

  @Override
  public Optional<Index> read() {
    return tables.complete() ? Optional.of(new WholeIndex(tables).read()) : Optional.empty();
  }

  @Override
  public void write(Index index) {
    Segment all =
        new Segment(
            "",
            index.nodes(),
            index.edges(),
            index.postings().words(),
            index.postings().lengths(),
            index.terms());
    write(List.of(all).iterator(), index.routes().iterator(), index.meta());
  }

  /**
   * Replaces the index with the segments' tables; the folder reads as none until the last table is
   * down.
   */
  public void write(Iterator<Segment> segments, Iterator<Route> routes, IndexMeta meta) {
    new FolderWriter(folder, legacy).write(segments, routes, meta);
  }
}
