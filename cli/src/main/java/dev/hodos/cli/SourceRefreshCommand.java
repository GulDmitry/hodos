package dev.hodos.cli;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(
    name = "refresh",
    description =
        "Fetches each git URL and serves its ref's new commit; a running server reads it at its"
            + " next call.",
    mixinStandardHelpOptions = true)
final class SourceRefreshCommand implements Callable<Integer> {

  @Parameters(paramLabel = "<git URL>", arity = "1..*", description = "The sources to refresh.")
  private List<String> urls = new ArrayList<>();

  @Mixin private final SourceOptions sources = new SourceOptions();

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    for (String url : urls) {
      if (!url.contains("://")) {
        throw new ParameterException(
            spec.commandLine(), "`" + url + "` is a folder: it is read as it is, never refreshed");
      }
      sources
          .unserved(url)
          .ifPresent(refusal -> {
            throw new ParameterException(spec.commandLine(), refusal);
          });
      spec.commandLine().getOut().println(url + " " + sources.refreshed(url).getFileName());
    }
    return 0;
  }
}
