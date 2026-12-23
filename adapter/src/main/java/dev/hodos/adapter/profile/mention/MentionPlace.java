package dev.hodos.adapter.profile.mention;

import java.util.Map;

record MentionPlace(String scope, Map<String, String> prefixes) {
  MentionPlace {
    prefixes = Map.copyOf(prefixes);
  }
}
