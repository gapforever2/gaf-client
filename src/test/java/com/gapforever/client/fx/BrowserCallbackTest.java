package com.gapforever.client.fx;

import com.gapforever.client.chat.UrlPreviewResolver;
import com.gapforever.client.clan.ClanService;
import com.gapforever.client.config.ClientProperties;
import com.gapforever.client.i18n.I18n;
import com.gapforever.client.main.event.ShowReplayEvent;
import com.gapforever.client.notification.NotificationService;
import com.gapforever.client.player.PlayerService;
import com.gapforever.client.replay.ReplayService;
import com.gapforever.client.test.UITest;
import com.gapforever.client.theme.UiService;
import com.google.common.eventbus.EventBus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.testfx.util.WaitForAsyncUtils;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

public class BrowserCallbackTest extends UITest {

  @InjectMocks
  private BrowserCallback instance;
  @Mock
  private PlatformService platformService;
  @Mock
  private UrlPreviewResolver urlPreviewResolver;
  @Mock
  private ReplayService replayService;
  @Mock
  private EventBus eventBus;
  @Mock
  private ClanService clanService;
  @Mock
  private UiService uiService;
  @Mock
  private PlayerService playerService;
  @Mock
  private I18n i18n;
  @Mock
  private NotificationService notificationService;
  @Spy
  private ClientProperties clientProperties = new ClientProperties();

  @BeforeEach
  public void setUp() throws Exception {
    clientProperties.getVault().setReplayDownloadUrlFormat("replayId=%s");
    instance.afterPropertiesSet();
  }

  @Test
  public void testOpenReplayUrl() {
    instance.openUrl("replayId=12");
    WaitForAsyncUtils.waitForFxEvents();
    verify(eventBus).post(any(ShowReplayEvent.class));
  }
}