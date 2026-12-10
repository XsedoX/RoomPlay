package com.xsedox.roomplay_backend.testdata.builders;

import java.net.URI;

import com.xsedox.roomplay_backend.domain.shared.value_objects.music_providers.MusicProvider;
import com.xsedox.roomplay_backend.domain.shared.value_objects.songs_data.SongData;

import com.xsedox.roomplay_backend.testdata.defaults.SongDataDefaults;

public final class SongDataTestDataBuilder {
  private String defaultExternalId = SongDataDefaults.EXTERNAL_ID;
  private String defaultTitle = SongDataDefaults.TITLE;
  private String defaultAuthor = SongDataDefaults.AUTHOR;
  private int defaultDurationSeconds = SongDataDefaults.DURATION_SECONDS;
  private URI defaultAlbumCoverUrl = SongDataDefaults.ALBUM_COVER_URL;
  private MusicProvider defaultMusicProvider = SongDataDefaults.MUSIC_PROVIDER;
  private String defaultIsrc = SongDataDefaults.ISRC;

  private SongDataTestDataBuilder() {
  }

  public static SongDataTestDataBuilder songData() {
    return new SongDataTestDataBuilder();
  }

  public SongDataTestDataBuilder withExternalId(String externalId) {
    defaultExternalId = externalId;
    return this;
  }

  public SongDataTestDataBuilder withTitle(String title) {
    defaultTitle = title;
    return this;
  }

  public SongDataTestDataBuilder withAuthor(String author) {
    defaultAuthor = author;
    return this;
  }

  public SongDataTestDataBuilder withDurationSeconds(int durationSeconds) {
    defaultDurationSeconds = durationSeconds;
    return this;
  }

  public SongDataTestDataBuilder withAlbumCoverUrl(URI albumCoverUrl) {
    defaultAlbumCoverUrl = albumCoverUrl;
    return this;
  }

  public SongDataTestDataBuilder withMusicProvider(MusicProvider musicProvider) {
    defaultMusicProvider = musicProvider;
    return this;
  }

  public SongDataTestDataBuilder withIsrc(String isrc) {
    defaultIsrc = isrc;
    return this;
  }

  public SongData build() {
    return SongData.create(defaultExternalId, defaultTitle, defaultAuthor, defaultDurationSeconds,
        defaultAlbumCoverUrl, defaultMusicProvider, defaultIsrc)
        .orElseThrowOnError(error -> new IllegalStateException(error.message()));
  }
}
