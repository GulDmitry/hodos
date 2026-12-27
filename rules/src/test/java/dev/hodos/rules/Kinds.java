package dev.hodos.rules;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaModifier;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

// The kinds table of ARCHITECTURE.md read against the compiled main classes: every class and folder
// a row names exists, every gate is named, and a kind's interface is implemented only in the
// folders its row names.
final class Kinds {

  private static final Pattern TICKED = Pattern.compile("`([^`]+)`");
  private static final Pattern CLASS_NAME = Pattern.compile("[A-Z][A-Za-z0-9]*");
  private static final Pattern PATH =
      Pattern.compile("(core|check|nav|advise|proof|adapter|cli)/\\S*");
  private static final String PREFIX = "dev.hodos.";
  private static final String ADAPTER = PREFIX + "adapter.";

  private final JavaClasses main;
  private final TreeFiles files = new TreeFiles();
  private final List<Row> rows;

  Kinds(CodeBase codeBase) {
    main = codeBase.mainClasses();
    rows = rows(codeBase.text("ARCHITECTURE.md"));
  }

  List<String> gatesNotNamedInGateRow() {
    String row =
        rows.stream().filter(each -> "gate".equals(each.kind())).findFirst().orElseThrow().line();
    return main.stream()
        .filter(type -> type.getEnclosingClass().isEmpty() && isGate(type))
        .map(JavaClass::getSimpleName)
        .filter(name -> !row.contains("`" + name + "`"))
        .sorted()
        .toList();
  }

  List<String> namesNoClassOrFolder() {
    return rows.stream()
        .flatMap(row ->
            row.tokens().stream()
                .filter(token -> !exists(token))
                .map(token -> row.kind() + ": " + token))
        .toList();
  }

  List<String> implementationsOutsideTheirRow() {
    return rows.stream().flatMap(row -> outside(row).stream()).sorted().toList();
  }

  private List<String> outside(Row row) {
    List<String> held =
        row.interfaces().stream()
            .map(PREFIX::concat)
            .map(name -> name.replace('/', '.'))
            .filter(main::contain)
            .filter(name -> main.get(name).isInterface())
            .toList();
    List<Pattern> places = row.places().stream().map(Kinds::place).toList();
    return main.stream()
        .filter(type -> !type.isInterface() && type.getEnclosingClass().isEmpty())
        .filter(type -> held.stream().anyMatch(type::isAssignableTo))
        .filter(type -> places.stream().noneMatch(place -> place.matcher(type.getName()).matches()))
        .map(type -> row.kind() + ": " + type.getName())
        .toList();
  }

  List<String> adapterPackagesNamedByNoRow() {
    List<String> named =
        rows.stream().flatMap(row -> ticked(row.line()).stream()).distinct().toList();
    return main.stream()
        .map(JavaClass::getPackageName)
        .filter(name -> name.startsWith(ADAPTER))
        .distinct()
        .filter(name -> !named.contains(name.substring(PREFIX.length()).replace('.', '/') + "/"))
        .sorted()
        .toList();
  }

  List<String> adapterClassesServingAnotherKindsPackage() {
    return main.stream()
        .filter(
            type -> type.getEnclosingClass().isEmpty() && type.getPackageName().startsWith(ADAPTER))
        .map(type -> {
          List<Row> naming =
              rows.stream()
                  .filter(row -> ticked(row.line()).contains(type.getSimpleName()))
                  .toList();
          boolean served = naming.stream().anyMatch(row -> row.places().contains(folder(type)));
          return naming.isEmpty() || served
              ? ""
              : type.getName() + " is named by " + naming.getFirst().kind();
        })
        .filter(violation -> !violation.isEmpty())
        .sorted()
        .toList();
  }

  private static String folder(JavaClass type) {
    return type.getPackageName().substring(PREFIX.length()).replace('.', '/') + "/";
  }

  private boolean isGate(JavaClass type) {
    return !type.isInterface()
        && !type.isAnonymousClass()
        && !type.getModifiers().contains(JavaModifier.ABSTRACT)
        && type.isAssignableTo("dev.hodos.core.gate.Gate");
  }

  private boolean exists(String token) {
    if (token.endsWith("/")) {
      String name = PREFIX + token.substring(0, token.length() - 1).replace('/', '.');
      return main.stream()
              .anyMatch(type ->
                  type.getPackageName().equals(name)
                      || type.getPackageName().startsWith(name + "."))
          || !files.underIfPresent(token).isEmpty();
    }
    if (token.contains("/")) {
      return main.contain(PREFIX + token.replace('/', '.'));
    }
    return main.stream().anyMatch(type -> type.getSimpleName().equals(token));
  }

  private static Pattern place(String token) {
    String name = PREFIX + token.replace('/', '.');
    if (!token.endsWith("/")) {
      return Pattern.compile(Pattern.quote(name));
    }
    return Pattern.compile(
        Arrays.stream(name.substring(0, name.length() - 1).split("<[^>]*>", -1))
                .map(Pattern::quote)
                .collect(Collectors.joining("[^.]+"))
            + "(\\..+)?\\.[^.]+");
  }

  private static List<Row> rows(String page) {
    int start = page.indexOf("## The kinds");
    int end = page.indexOf("\n## ", start + 1);
    return page.substring(start, end < 0 ? page.length() : end)
        .lines()
        .filter(line -> line.startsWith("| ") && !line.startsWith("| kind "))
        .map(Kinds::row)
        .toList();
  }

  private static Row row(String line) {
    List<String> cells = Arrays.stream(line.split("\\s\\|\\s", -1)).map(String::strip).toList();
    return new Row(cells.get(0).substring(1).strip(), cells.get(2), cells.get(3), line);
  }

  private static List<String> ticked(String cell) {
    return TICKED.matcher(cell).results().map(found -> found.group(1)).toList();
  }

  private record Row(String kind, String interfaceCell, String implementationCell, String line) {

    List<String> tokens() {
      return ticked(line).stream()
          .filter(token -> CLASS_NAME.matcher(token).matches() || PATH.matcher(token).matches())
          .filter(token -> !token.contains("<"))
          .toList();
    }

    List<String> interfaces() {
      return ticked(interfaceCell).stream().filter(token -> token.contains("/")).toList();
    }

    List<String> places() {
      return ticked(implementationCell).stream().filter(token -> token.contains("/")).toList();
    }
  }
}
