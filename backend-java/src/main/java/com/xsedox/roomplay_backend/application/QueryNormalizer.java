package com.xsedox.roomplay_backend.application;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

public final class QueryNormalizer {

  private QueryNormalizer() {
  }

  /**
   * Turns "Daft Punk - Get Lucky!" and " get lucky daft punk "
   * into the exact same canonical key: "daft+get+lucky+punk".
   */
  public static String canonicalize(String rawQuery) {
    if (rawQuery == null)
      return "";

    // 1. Strip accents (e.g., "Beyoncé" -> "Beyonce")
    String noAccents = Normalizer.normalize(rawQuery, Normalizer.Form.NFD)
        .replaceAll("\\p{M}+", "");

    // 2. Lowercase, drop punctuation, split on whitespace, deduplicate & sort
    // tokens
    return Arrays.stream(noAccents.toLowerCase(Locale.ROOT)
        .replaceAll("[^a-z0-9\\s]", " ")
        .trim()
        .split("\\s+"))
        .filter(token -> !token.isBlank())
        .distinct()
        .sorted()
        .collect(Collectors.joining("+"));
  }
}
