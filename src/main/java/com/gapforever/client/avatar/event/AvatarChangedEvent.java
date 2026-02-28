package com.gapforever.client.avatar.event;

import com.gapforever.client.domain.AvatarBean;
import org.jetbrains.annotations.Nullable;

public class AvatarChangedEvent {
  private final AvatarBean avatar;

  public AvatarChangedEvent(@Nullable AvatarBean avatarBean) {
    this.avatar = avatarBean;
  }

  @Nullable
  public AvatarBean getAvatar() {
    return avatar;
  }
}
