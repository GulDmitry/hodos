package dev.hodos.cli;

import picocli.CommandLine.Command;

@Command(
    name = "profile",
    description = "Works on the profile a format is read through.",
    mixinStandardHelpOptions = true,
    subcommands = {ProfileTestCommand.class, ProfileSuggestCommand.class})
final class ProfileCommand {}
