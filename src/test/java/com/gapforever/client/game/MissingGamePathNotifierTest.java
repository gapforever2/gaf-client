package com.gapforever.client.game;

import com.gapforever.client.i18n.I18n;
import com.gapforever.client.notification.ImmediateNotification;
import com.gapforever.client.notification.NotificationService;
import com.gapforever.client.notification.PersistentNotification;
import com.gapforever.client.preferences.event.MissingGamePathEvent;
import com.gapforever.client.test.ServiceTest;
import com.google.common.eventbus.EventBus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

public class MissingGamePathNotifierTest extends ServiceTest {
  @Mock
  private I18n i18n;
  @Mock
  private NotificationService notificationService;

  @InjectMocks
  private MissingGamePathNotifier instance;
  @Mock
  private EventBus eventBus;

  @BeforeEach
  public void setUp() {
    instance.afterPropertiesSet();
  }

  @Test
  public void testImmediateNotificationOnUrgentEvent() {
    instance.onMissingGamePathEvent(new MissingGamePathEvent(true));

    verify(notificationService).addNotification(any(ImmediateNotification.class));
  }

  @Test
  public void testPersistentNotificationOnDefaultEvent() {
    instance.onMissingGamePathEvent(new MissingGamePathEvent());

    verify(notificationService).addNotification(any(PersistentNotification.class));
  }
}
