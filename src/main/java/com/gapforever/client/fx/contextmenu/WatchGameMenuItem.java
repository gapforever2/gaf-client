package com.gapforever.client.fx.contextmenu;

import com.gapforever.client.domain.PlayerBean;
import com.gapforever.client.game.PlayerStatus;
import com.gapforever.client.i18n.I18n;
import com.gapforever.client.notification.NotificationService;
import com.gapforever.client.replay.LiveReplayService;
import com.gapforever.client.util.Assert;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@RequiredArgsConstructor
public class WatchGameMenuItem extends AbstractMenuItem<PlayerBean> {

  private final I18n i18n;
  private final LiveReplayService liveReplayService;
  private final NotificationService notificationService;

  @Override
  protected void onClicked() {
    Assert.checkNullIllegalState(object, "no player has been set");
    try {
      liveReplayService.runLiveReplay(object.getGame().getId());
    } catch (Exception e) {
      log.error("Cannot display live replay", e);
      notificationService.addImmediateErrorNotification(e, "replays.live.loadFailure.message");
    }
  }

  @Override
  protected String getStyleIcon() {
    return "play-circle-outline-icon";
  }

  @Override
  protected boolean isItemVisible() {
    return object != null && object.getStatus() == PlayerStatus.PLAYING;
  }

  @Override
  protected String getItemText() {
    return i18n.get("chat.userContext.viewLiveReplay");
  }
}
