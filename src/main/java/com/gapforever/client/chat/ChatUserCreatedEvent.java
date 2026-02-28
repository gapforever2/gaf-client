package com.gapforever.client.chat;

import lombok.Value;

@Value
public class ChatUserCreatedEvent {
  ChatChannelUser chatChannelUser;
}
