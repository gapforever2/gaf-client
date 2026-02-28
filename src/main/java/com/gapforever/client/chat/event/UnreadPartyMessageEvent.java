package com.gapforever.client.chat.event;

import com.gapforever.client.chat.ChatMessage;
import lombok.Data;

@Data
public class UnreadPartyMessageEvent {
  private final ChatMessage message;
}