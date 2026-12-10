package com.xsedox.roomplay_backend.testdata.defaults;

import java.net.URI;

import com.xsedox.roomplay_backend.domain.shared.value_objects.music_providers.MusicProvider;

public final class SongDataDefaults {
  public static final String EXTERNAL_ID = "external-test-song";
  public static final String TITLE = "Test Song";
  public static final String AUTHOR = "Test Artist";
  public static final int DURATION_SECONDS = 180;
  public static final URI ALBUM_COVER_URL = URI.create("https://example.com/cover.jpg");
  public static final MusicProvider MUSIC_PROVIDER = MusicProvider.SPOTIFY;
  public static final String ISRC = null;

  private SongDataDefaults() {
  }
}
