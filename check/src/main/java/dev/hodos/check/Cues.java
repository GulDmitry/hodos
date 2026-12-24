package dev.hodos.check;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Whether a comment reads as an instruction: a sentence of three words or more holding one cue. A
 * cue is groups parted by spaces, each a choice of whole words parted by {@code |}; a {@code :} or
 * {@code =} joins two words into one, so a marker of keys is no sentence.
 */
final class Cues {

  private static final int SENTENCE = 3;
  private static final Pattern JOIN = Pattern.compile("\\s*[:=]\\s*");
  private static final Pattern NO_WORD = Pattern.compile("[^\\p{L}\\p{N}]+");

  private final List<List<List<String>>> groups;

  Cues(List<String> cues) {
    groups =
        cues.stream()
            .map(cue ->
                Arrays.stream(cue.strip().toLowerCase(Locale.ROOT).split("\\s+"))
                    .map(group -> List.of(group.split("\\|")))
                    .toList())
            .toList();
  }

  Optional<String> cue(String comment) {
    String joined = JOIN.matcher(comment.strip()).replaceAll(":");
    if (joined.split("\\s+").length < SENTENCE) {
      return Optional.empty();
    }
    Set<String> words = Set.copyOf(Arrays.asList(NO_WORD.split(joined.toLowerCase(Locale.ROOT))));
    return groups.stream()
        .filter(cue -> cue.stream().allMatch(group -> group.stream().anyMatch(words::contains)))
        .findFirst()
        .map(cue ->
            cue.stream()
                .map(group -> group.stream().filter(words::contains).findFirst().orElseThrow())
                .collect(Collectors.joining(" ")));
  }
}
