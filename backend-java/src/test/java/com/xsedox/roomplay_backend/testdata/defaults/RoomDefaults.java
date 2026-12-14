package com.xsedox.roomplay_backend.testdata.defaults;

import java.time.Instant;
import java.util.Set;

import com.xsedox.roomplay_backend.domain.rooms.enqueued_songs.EnqueuedSong;
import com.xsedox.roomplay_backend.domain.rooms.rooms_members_metadata.RoomsMembersMetadata;
import com.xsedox.roomplay_backend.domain.shared.value_objects.encypted_strings.EncryptedString;
import com.xsedox.roomplay_backend.domain.shared.value_objects.hashed_strings.HashedString;

public final class RoomDefaults {
  public static final String ROOM_NAME = "Test Room";
  public static final HashedString PASSWORD_HASH = new HashedString("$hashed-password");
  public static final EncryptedString ENCRYPTED_QR_CODE = new EncryptedString("encrypted-qr-code");
  public static final Instant CREATED_AT = Instant.parse("2024-01-01T00:00:00Z");
  public static final Set<RoomsMembersMetadata> ADDITIONAL_MEMBERS = Set.of();
  public static final Set<EnqueuedSong> ENQUEUED_SONGS = Set.of();
  public static final Short BOOST_COOLDOWN_SECONDS = null;

  private RoomDefaults() {
  }
}
