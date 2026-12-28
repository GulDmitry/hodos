package dev.hodos.adapter.profile;

import java.util.Collections;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;

public record FixtureRun(List<String> differences, SortedSet<String> unfired) {

  public FixtureRun {
    differences = List.copyOf(differences);
    unfired = Collections.unmodifiableSortedSet(new TreeSet<>(unfired));
  }
}
