package com.gapforever.client.game;

import com.gapforever.client.i18n.I18n;
import com.gapforever.client.notification.Action;
import com.gapforever.client.notification.ImmediateNotification;
import com.gapforever.client.notification.NotificationService;
import com.gapforever.client.notification.PersistentNotification;
import com.gapforever.client.notification.Severity;
import com.gapforever.client.preferences.event.MissingGamePathEvent;
import com.gapforever.client.ui.preferences.event.GameDirectoryChooseEvent;
import com.google.common.eventbus.EventBus;
import com.google.common.eventbus.Subscribe;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
public class MissingGamePathNotifier implements InitializingBean {

  private final EventBus eventBus;
  private final I18n i18n;
  private final NotificationService notificationService;

  @Override
  public void afterPropertiesSet() {
    eventBus.register(this);
  }

  @Subscribe
  public void onMissingGamePathEvent(MissingGamePathEvent event) {
    List<Action> actions = Collections.singletonList(
        new Action(i18n.get("missingGamePath.locate"), chooseEvent -> eventBus.post(new GameDirectoryChooseEvent()))
    );
    String notificationText = i18n.get("missingGamePath.notification");

    if (event.isImmediateUserActionRequired()) {
      notificationService.addNotification(new ImmediateNotification(notificationText, notificationText, Severity.WARN, actions));
    } else {
      notificationService.addNotification(new PersistentNotification(notificationText, Severity.WARN, actions));
    }
  }
}
