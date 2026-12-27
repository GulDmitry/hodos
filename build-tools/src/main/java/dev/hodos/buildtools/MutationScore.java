package dev.hodos.buildtools;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

public final class MutationScore {

  private final Set<String> equivalent;

  MutationScore(String registerTsv) {
    equivalent =
        registerTsv
            .lines()
            .skip(1)
            .filter(row -> !row.isBlank())
            .map(row -> row.split("\t", 4))
            .map(columns -> String.join("\t", columns[0], columns[1], columns[2]))
            .collect(Collectors.toUnmodifiableSet());
  }

  public static void main(String[] args) {
    new MutationScore(PitestDiff.read(args[0]))
        .lines(Arrays.stream(args).skip(1).map(Path::of).toList())
        .forEach(System.out::println);
  }

  List<String> lines(List<Path> reports) {
    List<Path> present = reports.stream().filter(Files::exists).toList();
    Stream<String> missing =
        reports.stream()
            .filter(report -> !Files.exists(report))
            .map(report -> "no mutation report: " + module(report));
    Stream<String> score =
        present.isEmpty()
            ? Stream.of("no mutation report in any module: no score")
            : Stream.of(of(present).line());
    return Stream.concat(missing, score).toList();
  }

  private static String module(Path report) {
    return report.getName(report.getNameCount() - 5).toString();
  }

  Score of(List<Path> reports) {
    int killed = 0;
    int alive = 0;
    int explained = 0;
    for (Path report : reports) {
      NodeList nodes = parse(report).getElementsByTagName("mutation");
      for (int index = 0; index < nodes.getLength(); index++) {
        Element mutation = (Element) nodes.item(index);
        String status = mutation.getAttribute("status");
        if ("KILLED".equals(status) || "TIMED_OUT".equals(status)) {
          killed++;
        } else if ("SURVIVED".equals(status) || "NO_COVERAGE".equals(status)) {
          alive++;
          if (equivalent.contains(key(mutation))) {
            explained++;
          }
        }
      }
    }
    return new Score(killed, killed + alive, explained);
  }

  private static String key(Element mutation) {
    String mutator = text(mutation, "mutator");
    return String.join(
        "\t",
        text(mutation, "mutatedClass"),
        text(mutation, "mutatedMethod"),
        mutator.substring(mutator.lastIndexOf('.') + 1));
  }

  private static String text(Element mutation, String child) {
    return mutation.getElementsByTagName(child).item(0).getTextContent();
  }

  private static Element parse(Path report) {
    try {
      DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
      factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
      return factory.newDocumentBuilder().parse(report.toFile()).getDocumentElement();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + report, e);
    } catch (ParserConfigurationException | SAXException e) {
      throw new IllegalArgumentException("mutation report " + report + " is no XML", e);
    }
  }

  record Score(int killed, int all, int equivalent) {

    double percent() {
      int counted = all - equivalent;
      return counted == 0 ? 100.0 : 100.0 * killed / counted;
    }

    String line() {
      return String.format(
          Locale.ROOT,
          "mutation score %.1f%%: %d killed of %d, less %d equivalent",
          percent(),
          killed,
          all,
          equivalent);
    }
  }
}
