package dev.hodos.cli.compose;

import picocli.CommandLine.Model.CommandSpec;

public record HostedCommand(CommandSpec spec, Hosting hosting) {}
