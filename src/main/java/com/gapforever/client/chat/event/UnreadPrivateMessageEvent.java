package com.gapforever.client.chat.event;

import com.gapforever.client.chat.ChatMessage;
import lombok.Data;

@Data
public class UnreadPrivateMessageEvent {
  private final ChatMessage message;
}
