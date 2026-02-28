package com.gapforever.client.player;

import com.gapforever.client.domain.PlayerBean;
import lombok.Value;

@Value
public class PlayerOfflineEvent {
  PlayerBean player;
}
