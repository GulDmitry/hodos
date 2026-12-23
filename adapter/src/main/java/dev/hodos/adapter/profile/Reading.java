package dev.hodos.adapter.profile;

import dev.hodos.core.graph.Fragment;
import java.util.Collections;
import java.util.SortedSet;
import java.util.TreeSet;

public record Reading(Fragment pages, Fragment facts, SortedSet<String> fired) {

  public Reading {
    fired = Collections.unmodifiableSortedSet(new TreeSet<>(fired));
  }
}
