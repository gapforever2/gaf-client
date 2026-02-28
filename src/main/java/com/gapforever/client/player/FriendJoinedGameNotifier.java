package com.gapforever.client.player;

import com.gapforever.client.audio.AudioService;
import com.gapforever.client.domain.GameBean;
import com.gapforever.client.domain.PlayerBean;
import com.gapforever.client.game.JoinGameHelper;
import com.gapforever.client.i18n.I18n;
import com.gapforever.client.notification.NotificationService;
import com.gapforever.client.notification.TransientNotification;
import com.gapforever.client.player.event.FriendJoinedGameEvent;
import com.gapforever.client.preferences.PreferencesService;
import com.gapforever.client.util.IdenticonUtil;
import com.google.common.eventbus.EventBus;
import com.google.common.eventbus.Subscribe;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

/**
 * Displays a notification whenever a friend joins a preferences (if enabled in settings).
 */
@Component
@RequiredArgsConstructor
public class FriendJoinedGameNotifier implements InitializingBean {

  private final NotificationService notificationService;
  private final I18n i18n;
  private final EventBus eventBus;
  private final JoinGameHelper joinGameHelper;
  private final PreferencesService preferencesService;
  private final AudioService audioService;

  @Override
  public void afterPropertiesSet() {
    eventBus.register(this);
  }

  @Subscribe
  public void onFriendJoinedGame(FriendJoinedGameEvent event) {
    PlayerBean player = event.getPlayer();
    GameBean game = event.getGame();
    if (preferencesService.getPreferences().getNotification().isFriendJoinsGameSoundEnabled()) {
      audioService.playFriendJoinsGameSound();
    }

    if (preferencesService.getPreferences().getNotification().isFriendJoinsGameToastEnabled()) {
      notificationService.addNotification(new TransientNotification(
          i18n.get("friend.joinedGameNotification.title", player.getUsername(), game.getTitle()),
          i18n.get("friend.joinedGameNotification.action"),
          IdenticonUtil.createIdenticon(player.getId()),
          event1 -> joinGameHelper.join(player.getGame())
      ));
    }
  }
}
