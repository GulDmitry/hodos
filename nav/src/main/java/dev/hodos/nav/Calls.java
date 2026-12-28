package dev.hodos.nav;

public record Calls(int made, int kept) {

  String text() {
    return made + kept == 0 ? "" : "calls: " + made + " made, " + kept + " kept\n";
  }
}
