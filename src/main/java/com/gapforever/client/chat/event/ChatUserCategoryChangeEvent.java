package com.gapforever.client.chat.event;

import com.gapforever.client.chat.ChatChannelUser;
import lombok.Value;

@Value
public class ChatUserCategoryChangeEvent {
  ChatChannelUser chatUser;
}
