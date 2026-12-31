package com.xsedox.roomplay_backend.application.contracts;

import com.xsedox.roomplay_backend.application.dtos.MusicDataProviderServiceSearchSongsDto;
import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;
import com.xsedox.roomplay_backend.domain.shared.value_objects.access_tokens.AccessToken;
import com.xsedox.roomplay_backend.domain.shared.value_objects.encypted_strings.EncryptedString;
import com.xsedox.roomplay_backend.domain.users.UserId;

import jakarta.annotation.Nullable;

/**
 * MusicProviderService
 */
public interface MusicDataProviderService {
  CustomResult<MusicDataProviderServiceSearchSongsDto, ApplicationError> searchSongs(UserId userId,
      AccessToken accessToken,
      EncryptedString refreshToken,
      String query,
      @Nullable String nextPageToken,
      int pageSize);
}
