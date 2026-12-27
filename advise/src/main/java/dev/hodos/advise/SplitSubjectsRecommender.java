package dev.hodos.advise;

import dev.hodos.core.advise.Evidence;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.advise.Recommender;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SpecTree;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class SplitSubjectsRecommender implements Recommender {

  private static final Evidence EVIDENCE =
      new Evidence(
          false,
          "a requirement states one thing (INCOSE R18, ISO/IEC/IEEE 29148 singular); unmeasured, no"
              + " `nav` arm has compared the split with the whole");
  private static final int MIN_SUBJECTS = 2;
  private static final Pattern SENTENCES = Pattern.compile("[.;]");
  private static final Pattern CLAUSES = Pattern.compile(",|\\s(?:and|but)\\s");
  private static final Pattern LEAD_IN =
      Pattern.compile(
          "^(?:if|when|while|once|unless|otherwise|without|with|whether"
              + "|for|on|over|past|before|after|as)\\b.*",
          Pattern.CASE_INSENSITIVE);
  private static final Pattern ANAPHORA =
      Pattern.compile(
          "(?:.*\\s(?:it|they|them|one|one's)|one's|one"
              + "|one\\s+(?:missing|past|it|whose|matching|naming|on|in|before|at|only|of)\\b.*)",
          Pattern.CASE_INSENSITIVE);
  private static final Pattern CODE = Pattern.compile("`[^`]*`");
  private static final Pattern PRONOUN =
      Pattern.compile("(?:it|they|this|that|both|each)", Pattern.CASE_INSENSITIVE);
  private static final Pattern SHALL = Pattern.compile("\\sSHALL\\b");
  private static final Pattern LEAD = Pattern.compile("^.*\\bTHEN\\s+", Pattern.CASE_INSENSITIVE);

  @Override
  public List<Recommendation> recommend(SpecTree tree, List<Finding> findings) {
    return tree.graph().nodes().stream()
        .filter(node -> node.kind() == NodeKind.REQUIREMENT)
        .flatMap(node -> advise(tree, node).stream())
        .toList();
  }

  private static Optional<Recommendation> advise(SpecTree tree, Node node) {
    Span span = node.span();
    Set<String> subjects = subjects(own(tree, node));
    if (subjects.size() < MIN_SUBJECTS) {
      return Optional.empty();
    }
    List<String> targets = new ArrayList<>(List.of(span.file(), node.id().value()));
    return Optional.of(
        new Recommendation(
            "split-subjects",
            targets,
            "split `"
                + node.id().value()
                + "`, it holds SHALL clauses of "
                + subjects.stream().map(each -> "`" + each + "`").collect(Collectors.joining(", ")),
            List.of(),
            EVIDENCE));
  }

  private static String own(SpecTree tree, Node node) {
    Span span = node.span();
    List<String> lines = tree.text(span.file()).stream().flatMap(String::lines).toList();
    return IntStream.rangeClosed(span.firstLine() + 1, Math.min(span.lastLine(), lines.size()))
        .mapToObj(line -> lines.get(line - 1))
        .takeWhile(line -> !line.startsWith("#"))
        .collect(Collectors.joining(" "));
  }

  private static String withoutCodePunctuation(String text) {
    return CODE.matcher(text)
        .replaceAll(match -> Matcher.quoteReplacement(match.group().replaceAll("[.;,]", "")));
  }

  private static Set<String> subjects(String text) {
    return SENTENCES
        .splitAsStream(withoutCodePunctuation(text))
        .flatMap(sentence -> sentenceSubjects(sentence).stream())
        .collect(Collectors.toCollection(TreeSet::new));
  }

  private static Set<String> sentenceSubjects(String sentence) {
    Set<String> subjects = new TreeSet<>();
    boolean seenShall = false;
    int start = 0;
    Matcher separator = CLAUSES.matcher(sentence);
    boolean more = true;
    while (more) {
      more = separator.find();
      int end = more ? separator.start() : sentence.length();
      Matcher shall = SHALL.matcher(sentence.substring(start, end));
      if (shall.find()) {
        boolean wholeList = !seenShall && followsList(sentence, start);
        subjectOf(sentence.substring(wholeList ? 0 : start, start + shall.start()))
            .ifPresent(subjects::add);
        seenShall = true;
      }
      start = more ? separator.end() : end;
    }
    return subjects;
  }

  private static boolean followsList(String sentence, int start) {
    return start > 0 && !LEAD_IN.matcher(sentence.substring(0, start).strip()).matches();
  }

  private static Optional<String> subjectOf(String head) {
    String subject = LEAD.matcher(head.strip()).replaceFirst("").strip();
    if (subject.isEmpty()
        || PRONOUN.matcher(subject).matches()
        || ANAPHORA.matcher(subject).matches()) {
      return Optional.empty();
    }
    return Optional.of(subject.toLowerCase(Locale.ROOT));
  }
}
