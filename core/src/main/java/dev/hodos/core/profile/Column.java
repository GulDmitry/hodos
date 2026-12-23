package dev.hodos.core.profile;

public sealed interface Column {

  record Header(String text) implements Column {}

  record Position(int number) implements Column {}
}
