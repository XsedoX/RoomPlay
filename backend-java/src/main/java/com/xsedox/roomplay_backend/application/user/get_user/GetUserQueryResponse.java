package com.xsedox.roomplay_backend.application.user.get_user;

import com.xsedox.roomplay_backend.domain.shared.value_objects.music_providers.MusicProvider;

/**
 * GetUserQueryResponse
 */
public record GetUserQueryResponse(String name, String surname, MusicProvider musicProvider) {
}
