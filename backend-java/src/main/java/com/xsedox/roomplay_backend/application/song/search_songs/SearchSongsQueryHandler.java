package com.xsedox.roomplay_backend.application.song.search_songs;

import org.springframework.stereotype.Component;

import com.xsedox.roomplay_backend.application.contracts.ExternalCredentialsRepository;
import com.xsedox.roomplay_backend.application.contracts.MusicDataProviderService;
import com.xsedox.roomplay_backend.application.contracts.messaging.QueryHandler;
import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;

/**
 * SearchSongsQueryHandler
 */
@Component
public final class SearchSongsQueryHandler implements QueryHandler<SearchSongsQuery, SearchSongsQueryResponse> {
  private final MusicDataProviderService musicDataProviderService;
  private final ExternalCredentialsRepository externalCredentialsRepository;

  public SearchSongsQueryHandler(
      MusicDataProviderService musicDataProviderService,
      ExternalCredentialsRepository externalCredentialsRepository) {
    this.musicDataProviderService = musicDataProviderService;
    this.externalCredentialsRepository = externalCredentialsRepository;
  }

  @Override
  public CustomResult<SearchSongsQueryResponse, ApplicationError> handle(SearchSongsQuery query) {
    var externalCredentialsOptional = externalCredentialsRepository.findByUserId(query.userId());
    if (externalCredentialsOptional.isEmpty()) {
      return CustomResult.failure(SearchSongsErrors.EXTERNAL_CREDENTIALS_NOT_FOUND);
    }
    var externalCredentials = externalCredentialsOptional.get();
    var songsFromMusicProviderResult = musicDataProviderService.searchSongs(
        query.userId(),
        externalCredentials.getAccessToken(),
        externalCredentials.getRefreshToken(),
        query.query(),
        query.nextPageToken(),
        query.pageSize());
    if (songsFromMusicProviderResult.isFailure()) {
      return CustomResult.failure(songsFromMusicProviderResult.getError());
    }
    var songsFromMusicProvider = songsFromMusicProviderResult.getData();

    var songs = songsFromMusicProvider.songs().stream()
        .map(song -> new SearchSongsQuerySongDataDto(
            song.songId(),
            song.title(),
            song.author(),
            song.albumCoverUrl()))
        .toList();

    return CustomResult.success(new SearchSongsQueryResponse(
        songsFromMusicProvider.pageMeta(),
        songs));
  }

}
