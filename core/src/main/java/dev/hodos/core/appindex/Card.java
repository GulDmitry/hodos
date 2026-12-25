package dev.hodos.core.appindex;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public record Card(
    String id, String title, List<String> preconditions, List<Step> steps, List<String> states) {

  public Card {
    preconditions = List.copyOf(preconditions);
    steps = List.copyOf(steps);
    states = List.copyOf(states);
  }

  public Effect strongest() {
    return steps.stream().map(Step::effect).max(Enum::compareTo).orElse(Effect.READ);
  }

  public String fingerprint() {
    String text =
        Stream.of(
                Stream.of(id, title),
                preconditions.stream(),
                steps.stream().map(Step::toString),
                states.stream())
            .flatMap(each -> each)
            .collect(Collectors.joining("\n"));
    String algorithm = "SHA-256";
    try {
      return HexFormat.of()
          .formatHex(
              MessageDigest.getInstance(algorithm).digest(text.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("the JDK holds no " + algorithm, e);
    }
  }
}
