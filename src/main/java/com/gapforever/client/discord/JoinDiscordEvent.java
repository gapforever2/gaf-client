package com.gapforever.client.discord;

import lombok.Value;

/** Fired when the user wants to join the Discord Server. */
@Value
public class JoinDiscordEvent {
  String channelUrl;
}
