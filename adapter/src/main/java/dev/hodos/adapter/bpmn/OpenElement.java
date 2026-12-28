package dev.hodos.adapter.bpmn;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.xml.stream.XMLStreamReader;
import org.jspecify.annotations.Nullable;

record OpenElement(
    String kind, String id, int first, String name, String from, String to, String called) {

  private static final Pattern NAME = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");
  private static final String CLASS = "class";

  static OpenElement of(XMLStreamReader reader) {
    return new OpenElement(
        reader.getLocalName(),
        orEmpty(reader.getAttributeValue(null, "id")),
        reader.getLocation().getLineNumber(),
        orEmpty(reader.getAttributeValue(null, "name")),
        orEmpty(reader.getAttributeValue(null, "sourceRef")),
        orEmpty(reader.getAttributeValue(null, "targetRef")),
        called(reader));
  }

  String title() {
    return name.isEmpty() ? id : name;
  }

  private static boolean isCalled(String attribute) {
    return CLASS.equals(attribute)
        || "delegateExpression".equals(attribute)
        || "expression".equals(attribute);
  }

  private static String orEmpty(@Nullable String value) {
    return value == null ? "" : value;
  }

  private static String called(XMLStreamReader reader) {
    for (int at = 0; at < reader.getAttributeCount(); at++) {
      if (isCalled(reader.getAttributeLocalName(at)) && !reader.getAttributePrefix(at).isEmpty()) {
        return symbol(reader.getAttributeLocalName(at), reader.getAttributeValue(at));
      }
    }
    return "";
  }

  private static String symbol(String attribute, String value) {
    if (CLASS.equals(attribute)) {
      return value.substring(value.lastIndexOf('.') + 1);
    }
    Matcher found = NAME.matcher(value.replace("${", "").strip());
    return found.lookingAt() ? found.group() : "";
  }
}
