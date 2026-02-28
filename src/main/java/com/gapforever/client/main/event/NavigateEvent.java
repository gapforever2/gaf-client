package com.gapforever.client.main.event;

import lombok.Data;

@Data
public class NavigateEvent {
  private final NavigationItem item;
}
