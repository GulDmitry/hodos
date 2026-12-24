package dev.hodos.adapter.process;

import dev.hodos.core.port.TestRun;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

final class JunitReports {

  private static final String DOCTYPES = "http://apache.org/xml/features/disallow-doctype-decl";

  private final DocumentBuilder builder;

  JunitReports() {
    try {
      DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
      factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
      factory.setFeature(DOCTYPES, true);
      builder = factory.newDocumentBuilder();
    } catch (ParserConfigurationException e) {
      throw new IllegalStateException("The JDK's XML parser refuses the feature " + DOCTYPES, e);
    }
  }

  static boolean isReport(Path file) {
    String name = file.getFileName().toString();
    return name.startsWith("TEST-") && name.endsWith(".xml");
  }

  List<TestRun.Result> read(List<Path> reports) {
    return reports.stream().flatMap(this::cases).distinct().toList();
  }

  private Stream<TestRun.Result> cases(Path report) {
    NodeList cases;
    try (var in = Files.newInputStream(report)) {
      cases = builder.parse(in).getElementsByTagName("testcase");
    } catch (SAXException _) {
      return Stream.empty();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + report, e);
    }
    return IntStream.range(0, cases.getLength())
        .mapToObj(index -> (Element) cases.item(index))
        .map(each ->
            new TestRun.Result(
                each.getAttribute("classname")
                    + "#"
                    + each.getAttribute("name").replaceFirst("\\(.*\\)$", ""),
                each.getElementsByTagName("failure").getLength()
                        + each.getElementsByTagName("error").getLength()
                    > 0));
  }
}
