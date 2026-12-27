package dev.hodos.nav.ablate;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.port.RewritingSpecTree;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.DocumentTree;
import java.util.Objects;
import java.util.Optional;

public final class MutatedTree extends RewritingSpecTree {

  private final Mutation mutation;

  public MutatedTree(SpecTree clean, Mutation mutation) {
    super(clean);
    this.mutation = mutation;
  }

  public int injected() {
    return mutation.injected();
  }

  @Override
  protected Graph rewritten() {
    return mutation.graph();
  }

  @Override
  public boolean holds(String path) {
    return mutation.texts().containsKey(path) || super.holds(path);
  }

  @Override
  public Optional<DocumentTree> document(String path) {
    return mutation.texts().containsKey(path)
        ? Optional.ofNullable(mutation.documents().get(path))
        : super.document(path);
  }

  @Override
  public Optional<String> text(String path) {
    return Optional.ofNullable(mutation.texts().get(path)).or(() -> super.text(path));
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof MutatedTree that
        && delegate().equals(that.delegate())
        && mutation.equals(that.mutation);
  }

  @Override
  public int hashCode() {
    return Objects.hash(delegate(), mutation);
  }
}
