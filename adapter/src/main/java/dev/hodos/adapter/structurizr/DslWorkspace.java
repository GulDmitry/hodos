package dev.hodos.adapter.structurizr;

import com.structurizr.dsl.Features;
import com.structurizr.dsl.StructurizrDslParser;
import com.structurizr.dsl.StructurizrDslParserException;
import com.structurizr.io.WorkspaceWriterException;
import com.structurizr.io.json.JsonWriter;
import dev.hodos.core.config.ConfigurationException;
import java.io.IOException;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * A Structurizr DSL file as the workspace JSON export {@link WorkspaceLayer} reads, for a model
 * with no committed export. The parser runs with no script, plugin, component finder, environment
 * variable or HTTP; a URL include is refused before the parser sees it, so nothing is fetched.
 */
public final class DslWorkspace {

  private static final Pattern REMOTE_INCLUDE =
      Pattern.compile("^\\s*!include\\s+\"?(https?://\\S+?)\"?\\s*$", Pattern.MULTILINE);

  private final Path file;

  public DslWorkspace(Path file) {
    this.file = file;
  }

  public String json() {
    refuseRemoteIncludes();
    try {
      StructurizrDslParser parser = new StructurizrDslParser();
      Stream.of(
              Features.PLUGINS,
              Features.SCRIPTS,
              Features.COMPONENT_FINDER,
              Features.ENVIRONMENT,
              Features.HTTP,
              Features.HTTPS)
          .forEach(parser.getFeatures()::disable);
      parser.parse(file.toFile());
      StringWriter json = new StringWriter();
      new JsonWriter(true).write(parser.getWorkspace(), json);
      return json.toString();
    } catch (StructurizrDslParserException | WorkspaceWriterException e) {
      throw new ConfigurationException(file + ": " + e.getMessage(), e);
    }
  }

  private void refuseRemoteIncludes() {
    try {
      Matcher remote = REMOTE_INCLUDE.matcher(Files.readString(file, StandardCharsets.UTF_8));
      if (remote.find()) {
        throw new ConfigurationException(
            file + ": the DSL includes the URL `" + remote.group(1) + "`; hodos fetches nothing");
      }
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }
}
