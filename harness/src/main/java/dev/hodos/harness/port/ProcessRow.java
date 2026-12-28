package dev.hodos.harness.port;

// A process as the machine lists it: its working directory empty where unreadable, its
// environment the `NAME=value` words the system shows, empty where it hides them.
public record ProcessRow(
    long pid, long parent, String command, String directory, String environment) {}
