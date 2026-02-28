package com.gapforever.client.preferences;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum LanguageChannel {
  FRENCH("#french"),
  GERMAN("#german"),
  RUSSIAN("#russian");

  private final String channelName;
}
