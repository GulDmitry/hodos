package dev.hodos.buildtools;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

final class Survivors {

  private final ChangedLines changed;
  private final List<Equivalent> register;

  Survivors(ChangedLines changed, String registerTsv) {
    this.changed = changed;
    this.register =
        registerTsv.lines().skip(1).filter(row -> !row.isBlank()).map(Equivalent::of).toList();
  }

  List<String> on(List<String> mutationReports) {
    List<Mutant> mutants = mutationReports.stream().flatMap(r -> mutants(r).stream()).toList();
    List<Mutant> alive = mutants.stream().filter(Mutant::alive).toList();
    Set<String> mutated = mutants.stream().map(Mutant::type).collect(Collectors.toSet());
    List<String> findings = new ArrayList<>();
    alive.stream()
        .filter(m -> changed.touches(m.sourceFile(), m.line()))
        .filter(m -> register.stream().noneMatch(row -> row.explains(m)))
        .map(Mutant::finding)
        .forEach(findings::add);
    register.stream()
        .filter(row -> mutated.contains(row.type()))
        .filter(row -> alive.stream().noneMatch(row::explains))
        .map(row ->
            "register row %s %s %s matches no survivor"
                .formatted(row.type(), row.method(), row.mutator()))
        .forEach(findings::add);
    return List.copyOf(findings);
  }

  private static List<Mutant> mutants(String report) {
    try {
      DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
      factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
      NodeList nodes =
          factory
              .newDocumentBuilder()
              .parse(new InputSource(new StringReader(report)))
              .getElementsByTagName("mutation");
      return IntStream.range(0, nodes.getLength())
          .mapToObj(index -> Mutant.of((Element) nodes.item(index)))
          .toList();
    } catch (ParserConfigurationException | SAXException | IOException e) {
      String start = report.lines().findFirst().orElse("");
      throw new IllegalArgumentException("mutation report `" + start + "` is no XML", e);
    }
  }

  private record Mutant(
      String type,
      String method,
      int line,
      String mutator,
      String status,
      String sourceFile,
      String description) {

    static Mutant of(Element mutation) {
      String type = text(mutation, "mutatedClass");
      String mutator = text(mutation, "mutator");
      int packageEnd = type.lastIndexOf('.');
      return new Mutant(
          type,
          text(mutation, "mutatedMethod"),
          Integer.parseInt(text(mutation, "lineNumber")),
          mutator.substring(mutator.lastIndexOf('.') + 1),
          mutation.getAttribute("status"),
          type.substring(0, packageEnd + 1).replace('.', '/') + text(mutation, "sourceFile"),
          text(mutation, "description"));
    }

    boolean alive() {
      return "SURVIVED".equals(status) || "NO_COVERAGE".equals(status);
    }

    String finding() {
      return "%s:%d %s %s in %s: %s".formatted(type, line, mutator, status, method, description);
    }

    private static String text(Element mutation, String child) {
      return mutation.getElementsByTagName(child).item(0).getTextContent();
    }
  }

  private record Equivalent(String type, String method, String mutator) {

    static Equivalent of(String row) {
      String[] columns = row.split("\t", -1);
      if (columns.length != 4 || List.of(columns).stream().anyMatch(String::isBlank)) {
        throw new IllegalArgumentException(
            "register row `" + row + "` needs a class, a method, a mutator and a reason");
      }
      return new Equivalent(columns[0], columns[1], columns[2]);
    }

    boolean explains(Mutant mutant) {
      return type.equals(mutant.type())
          && method.equals(mutant.method())
          && mutator.equals(mutant.mutator());
    }
  }
}
