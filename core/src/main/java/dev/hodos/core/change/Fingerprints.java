package dev.hodos.core.change;

import dev.hodos.core.digest.Sha256;
import dev.hodos.core.graph.Node;
import dev.hodos.core.port.SpecTree;
import java.util.List;
import java.util.regex.Pattern;

/**
 * A node's fingerprint: the SHA-256 of its span's text, each run of white space read as one space.
 */
public final class Fingerprints {

  private static final Pattern SPACE = Pattern.compile("\\s+");

  private final SpecTree tree;

  public Fingerprints(SpecTree tree) {
    this.tree = tree;
  }

  public String of(Node node) {
    List<String> lines = tree.text(node.span().file()).orElse("").lines().toList();
    int first = Math.clamp(node.span().firstLine() - 1L, 0, lines.size());
    int last = Math.clamp(node.span().lastLine(), first, lines.size());
    return Sha256.of(
        SPACE.matcher(String.join(" ", lines.subList(first, last))).replaceAll(" ").strip());
  }
}
