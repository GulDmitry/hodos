package dev.hodos.adapter.index;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Consumer;

/** A stream of table rows that a reader pulls one at a time and that cannot remove one. */
abstract class RowIterator implements Iterator<TableLines.Row> {

  abstract TableLines.Row pop();

  @Override
  public final TableLines.Row next() {
    if (!hasNext()) {
      throw new NoSuchElementException("No row is left");
    }
    return pop();
  }

  @Override
  public void forEachRemaining(Consumer<? super TableLines.Row> action) {
    Iterator.super.forEachRemaining(action);
  }

  @Override
  public void remove() {
    Iterator.super.remove();
  }
}
