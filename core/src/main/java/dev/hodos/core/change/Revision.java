package dev.hodos.core.change;

import dev.hodos.core.port.SpecTree;
import dev.hodos.core.port.Symbols;

/** One revision of a tree as it is read: its graph and pages, and the code it names. */
public record Revision(SpecTree tree, Symbols symbols) {}
