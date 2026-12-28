package dev.hodos.adapter.profile.load;

import com.networknt.schema.Error;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SchemaRegistryConfig;
import com.networknt.schema.SpecificationVersion;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import tools.jackson.databind.JsonNode;

final class ProfileSchema {

  private static final String RESOURCE = "hodos-profile-1.schema.json";

  private final Schema schema;

  ProfileSchema() {
    SchemaRegistry registry =
        SchemaRegistry.withDefaultDialect(
            SpecificationVersion.DRAFT_2020_12,
            builder ->
                builder.schemaRegistryConfig(
                    SchemaRegistryConfig.builder()
                        .locale(Locale.ROOT)
                        .formatAssertionsEnabled(true)
                        .build()));
    try (InputStream in =
        Objects.requireNonNull(ProfileSchema.class.getResourceAsStream(RESOURCE), RESOURCE)) {
      schema = registry.getSchema(in);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + RESOURCE, e);
    }
  }

  List<String> problems(JsonNode profile) {
    return schema.validate(profile).stream()
        .sorted(
            Comparator.comparing((Error error) -> error.getInstanceLocation().toString())
                .thenComparing(Error::getMessage))
        .map(ProfileSchema::line)
        .toList();
  }

  private static String line(Error error) {
    String at = error.getInstanceLocation().toString();
    JsonNode value = error.getInstanceNode();
    return (at.isEmpty() ? "" : at + ": ")
        + (value != null && value.isValueNode() && !value.isNull()
            ? "`" + value.asString() + "` "
            : "")
        + error.getMessage();
  }
}
