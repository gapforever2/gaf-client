package com.gapforever.client.chat.event;

import com.gapforever.client.chat.ChatMessage;

public class ChatMessageEvent {

  private final ChatMessage message;

  public ChatMessageEvent(ChatMessage message) {
    this.message = message;
  }

  public ChatMessage getMessage() {
    return message;
  }

}
