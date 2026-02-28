package com.gapforever.client.replay;

import lombok.Data;

@Data
public class TrackingLiveReplay {

  private final Integer gameId;
  private final TrackingLiveReplayAction action;
}
