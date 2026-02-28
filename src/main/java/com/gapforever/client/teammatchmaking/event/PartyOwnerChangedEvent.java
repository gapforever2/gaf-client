package com.gapforever.client.teammatchmaking.event;

import com.gapforever.client.domain.PlayerBean;
import lombok.Value;

@Value
public class PartyOwnerChangedEvent {
  PlayerBean newOwner;
}
