package dev.hodos.check;

import dev.hodos.core.config.Hidden;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.gate.PageGate;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.Comment;
import dev.hodos.core.tree.EntryFile;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class HiddenGate implements PageGate {

  private static final String ID = "hidden";
  private static final int QUOTED = 60;
  private static final String COMMENT = "comment `";
  private static final int NEWLINE = '\n';

  private final Invisible invisible = new Invisible();
  private final Cues cues;
  private final List<EntryFile> entries;

  public HiddenGate(Hidden hidden, List<EntryFile> entries) {
    cues = new Cues(hidden.cues());
    this.entries = List.copyOf(entries);
  }

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree, String path) {
    if (tree.page(path).nodes().stream().noneMatch(node -> node.kind() == NodeKind.DOCUMENT)) {
      return GateResult.of(List.of());
    }
    Stream<Finding> characters = tree.text(path).stream().flatMap(text -> characters(path, text));
    Stream<Finding> comments =
        tree.comments(path).stream().flatMap(comment -> instruction(comment).stream());
    return GateResult.of(Stream.concat(characters, comments).toList());
  }

  @Override
  public GateResult run(SpecTree tree) {
    GateResult pages = PageGate.super.run(tree);
    Stream<Finding> characters =
        entries.stream().flatMap(entry -> characters(entry.path(), entry.text()));
    Stream<Finding> comments =
        entries.stream()
            .flatMap(entry -> entry.comments().stream())
            .flatMap(comment -> instruction(comment).stream());
    return new GateResult(
        Stream.concat(pages.findings().stream(), Stream.concat(characters, comments)).toList(),
        pages.notices());
  }

  private Stream<Finding> characters(String path, String text) {
    int[] points = text.codePoints().toArray();
    List<Finding> found = new ArrayList<>();
    int line = 1;
    int column = 1;
    int at = 0;
    while (at < points.length) {
      if (points[at] == NEWLINE) {
        line++;
        column = 1;
        at++;
      } else if (invisible.at(points, at)) {
        int start = at;
        while (at < points.length && invisible.at(points, at)) {
          at++;
        }
        found.add(new Finding(ID, path, line, held(column, points, start, at)));
        column += at - start;
      } else {
        column++;
        at++;
      }
    }
    return found.stream();
  }

  private static String held(int column, int[] points, int start, int end) {
    int count = end - start;
    String listed =
        Arrays.stream(points, start, end)
            .distinct()
            .mapToObj(point -> "`" + name(point) + "`")
            .collect(Collectors.joining(", "));
    return "column `"
        + column
        + "` holds "
        + (count == 1 ? "the invisible character " : count + " invisible characters ")
        + listed;
  }

  private static String name(int point) {
    return String.format(
            Locale.ROOT,
            "U+%04X %s",
            point,
            Optional.ofNullable(Character.getName(point)).orElse(""))
        .strip();
  }

  private Optional<Finding> instruction(Comment comment) {
    return cues.cue(comment.text())
        .map(cue ->
            new Finding(
                ID,
                comment.span().file(),
                comment.span().firstLine(),
                COMMENT
                    + quoted(comment)
                    + "` reads as an instruction to an agent: `"
                    + cue
                    + "`"));
  }

  public static boolean isComment(Finding finding) {
    return finding.message().startsWith(COMMENT);
  }

  private static String quoted(Comment comment) {
    String flat = String.join(" ", comment.text().strip().split("\\s+"));
    return flat.substring(0, Math.min(QUOTED, flat.length()));
  }
}
