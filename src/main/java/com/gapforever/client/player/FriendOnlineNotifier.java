package com.gapforever.client.player;

import com.gapforever.client.audio.AudioService;
import com.gapforever.client.chat.InitiatePrivateChatEvent;
import com.gapforever.client.domain.PlayerBean;
import com.gapforever.client.i18n.I18n;
import com.gapforever.client.main.event.NavigateEvent;
import com.gapforever.client.main.event.NavigationItem;
import com.gapforever.client.notification.NotificationService;
import com.gapforever.client.notification.TransientNotification;
import com.gapforever.client.preferences.NotificationsPrefs;
import com.gapforever.client.preferences.PreferencesService;
import com.gapforever.client.util.IdenticonUtil;
import com.google.common.eventbus.EventBus;
import com.google.common.eventbus.Subscribe;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

/**
 * Displays a notification whenever a friend comes online (if enabled in settings).
 */
@Component
@RequiredArgsConstructor
public class FriendOnlineNotifier implements InitializingBean {

  private final NotificationService notificationService;
  private final I18n i18n;
  private final EventBus eventBus;
  private final AudioService audioService;
  private final PlayerService playerService;
  private final PreferencesService preferencesService;

  @Override
  public void afterPropertiesSet() {
    eventBus.register(this);
  }

  @Subscribe
  public void onPlayerOnline(PlayerOnlineEvent event) {
    NotificationsPrefs notification = preferencesService.getPreferences().getNotification();
    PlayerBean player = event.getPlayer();

    if (player.getSocialStatus() != SocialStatus.FRIEND) {
      return;
    }

    if (notification.isFriendOnlineSoundEnabled()) {
      audioService.playFriendOnlineSound();
    }

    if (notification.isFriendOnlineToastEnabled()) {
      notificationService.addNotification(
          new TransientNotification(
              i18n.get("friend.nowOnlineNotification.title", player.getUsername()),
              i18n.get("friend.nowOnlineNotification.action"),
              IdenticonUtil.createIdenticon(player.getId()),
              actionEvent -> {
                eventBus.post(new NavigateEvent(NavigationItem.CHAT));
                eventBus.post(new InitiatePrivateChatEvent(player.getUsername()));
              }
          ));
    }
  }
}
