package com.gapforever.client.fa;

import com.gapforever.client.builders.GameBeanBuilder;
import com.gapforever.client.config.ClientProperties;
import com.gapforever.client.config.ClientProperties.ForgedAlliance;
import com.gapforever.client.domain.GameBean;
import com.gapforever.client.fa.relay.event.GameFullEvent;
import com.gapforever.client.fx.PlatformService;
import com.gapforever.client.game.GameService;
import com.gapforever.client.i18n.I18n;
import com.gapforever.client.map.MapService;
import com.gapforever.client.notification.NotificationService;
import com.gapforever.client.notification.TransientNotification;
import com.gapforever.client.test.ServiceTest;
import com.google.common.eventbus.EventBus;
import javafx.event.Event;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.concurrent.ExecutorService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

public class OnGameFullNotifierTest extends ServiceTest {
  @InjectMocks
  private OnGameFullNotifier instance;
  @Mock
  private EventBus eventBus;
  @Mock
  private ExecutorService executorService;
  @Mock
  private GameService gameService;
  @Mock
  private NotificationService notificationService;
  @Mock
  private I18n i18n;
  @Mock
  private MapService mapService;
  @Mock
  private PlatformService platformService;
  @Mock
  private ClientProperties clientProperties;

  private ForgedAlliance forgedAlliance;

  @BeforeEach
  public void setUp() throws Exception {
    forgedAlliance = new ForgedAlliance();
    when(clientProperties.getForgedAlliance()).thenReturn(forgedAlliance);

    instance.afterPropertiesSet();
    verify(eventBus).register(instance);
  }

  @Test
  public void testNotifyUserWhenGameLobbyWindowIsNotFocused() {
    GameBean game = GameBeanBuilder.create().defaultValues().get();
    when(gameService.getCurrentGame()).thenReturn(game);
    when(gameService.getRunningProcessId()).thenReturn(1L);
    when(platformService.getFocusedWindowProcessId()).thenReturn(2L);

    instance.onGameFull(new GameFullEvent());
    verify(notificationService).addNotification(any(TransientNotification.class));
  }

  @Test
  public void testDoNotNotifyUserWhenGameLobbyWindowIsFocused() {
    GameBean game = GameBeanBuilder.create().defaultValues().get();
    when(gameService.getCurrentGame()).thenReturn(game);
    when(gameService.getRunningProcessId()).thenReturn(1L);
    when(platformService.getFocusedWindowProcessId()).thenReturn(1L);

    instance.onGameFull(new GameFullEvent());
    verifyNoInteractions(notificationService);
  }

  @Test
  public void testFocusToFaWindowFromNonFaWindow() {
    GameBean game = GameBeanBuilder.create().defaultValues().get();
    when(gameService.getCurrentGame()).thenReturn(game);
    when(gameService.getRunningProcessId()).thenReturn(1L);
    when(platformService.getFocusedWindowProcessId()).thenReturn(2L);

    instance.onGameFull(new GameFullEvent());
    ArgumentCaptor<TransientNotification> argumentCaptor = ArgumentCaptor.forClass(TransientNotification.class);
    verify(notificationService).addNotification(argumentCaptor.capture());

    argumentCaptor.getValue().getActionCallback().call(any(Event.class));
    verify(platformService).focusWindow(forgedAlliance.getWindowTitle(), 1L);
    verify(platformService, never()).minimizeFocusedWindow();
  }

  @Test
  public void testFocusToFaWindowFromAnotherFaWindow() {
    GameBean game = GameBeanBuilder.create().defaultValues().get();
    when(gameService.getCurrentGame()).thenReturn(game);
    when(gameService.getRunningProcessId()).thenReturn(1L);
    when(platformService.getFocusedWindowProcessId()).thenReturn(2L);
    when(platformService.isWindowFocused(forgedAlliance.getWindowTitle())).thenReturn(true);

    instance.onGameFull(new GameFullEvent());
    ArgumentCaptor<TransientNotification> argumentCaptor = ArgumentCaptor.forClass(TransientNotification.class);
    verify(notificationService).addNotification(argumentCaptor.capture());

    argumentCaptor.getValue().getActionCallback().call(any(Event.class));
    verify(platformService).minimizeFocusedWindow();
    verify(platformService).focusWindow(forgedAlliance.getWindowTitle(), 1L);
  }

  @Test
  public void testStartFlashingFaWindow() {
    GameBean game = GameBeanBuilder.create().defaultValues().get();
    when(gameService.getCurrentGame()).thenReturn(game);
    when(gameService.getRunningProcessId()).thenReturn(1L);
    when(platformService.getFocusedWindowProcessId()).thenReturn(2L);

    instance.onGameFull(new GameFullEvent());
    ArgumentCaptor<Runnable> argumentCaptor = ArgumentCaptor.forClass(Runnable.class);
    verify(executorService).execute(argumentCaptor.capture());

    argumentCaptor.getValue().run();
    verify(platformService).startFlashingWindow(forgedAlliance.getWindowTitle(), 1L);
  }

  @Test
  public void testStopFlashingFaWindow() {
    GameBean game = GameBeanBuilder.create().defaultValues().get();
    when(gameService.getCurrentGame()).thenReturn(game);
    when(gameService.getRunningProcessId()).thenReturn(1L);
    when(platformService.getFocusedWindowProcessId()).thenReturn(2L);

    instance.onGameFull(new GameFullEvent());
    ArgumentCaptor<Runnable> argumentCaptor = ArgumentCaptor.forClass(Runnable.class);
    verify(executorService).execute(argumentCaptor.capture());

    when(gameService.isGameRunning()).thenReturn(true, true, true, true);
    when(platformService.isWindowFocused(forgedAlliance.getWindowTitle(), 1L)).thenReturn(false, false, false, true); // delay imitation

    argumentCaptor.getValue().run();
    verify(platformService).stopFlashingWindow(forgedAlliance.getWindowTitle(), 1L);
  }
}
