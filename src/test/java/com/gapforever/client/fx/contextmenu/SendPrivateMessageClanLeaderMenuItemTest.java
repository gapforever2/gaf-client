package com.gapforever.client.fx.contextmenu;

import com.gapforever.client.builders.ClanBeanBuilder;
import com.gapforever.client.builders.PlayerBeanBuilder;
import com.gapforever.client.chat.InitiatePrivateChatEvent;
import com.gapforever.client.domain.ClanBean;
import com.gapforever.client.domain.PlayerBean;
import com.gapforever.client.i18n.I18n;
import com.gapforever.client.player.PlayerService;
import com.gapforever.client.test.UITest;
import com.google.common.eventbus.EventBus;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class SendPrivateMessageClanLeaderMenuItemTest extends UITest {

  @Mock
  private I18n i18n;
  @Mock
  private PlayerService playerService;
  @Mock
  private EventBus eventBus;

  @InjectMocks
  private SendPrivateMessageClanLeaderMenuItem instance;

  @Test
  public void testSendMessageClanLeader() {
    PlayerBean player = PlayerBeanBuilder.create().defaultValues().id(100).get();
    when(playerService.getCurrentPlayer()).thenReturn(player);

    instance.setObject(ClanBeanBuilder.create().defaultValues().get());
    instance.onClicked();
    verify(eventBus).post(any(InitiatePrivateChatEvent.class));
  }

  @Test
  public void testVisibleItem() {
    ClanBean clan = ClanBeanBuilder.create().defaultValues().get();
    PlayerBean player = PlayerBeanBuilder.create().defaultValues().get();
    when(playerService.getCurrentPlayer()).thenReturn(player);
    when(playerService.isOnline(clan.getLeader().getId())).thenReturn(true);
    instance.setObject(clan);
    assertTrue(instance.isVisible());
  }

  @Test
  public void testInvisibleItemWhenNoClan() {
    instance.setObject(null);
    assertFalse(instance.isVisible());
  }

  @Test
  public void testInvisibleItemWhenOwnPlayerIsLeader() {
    ClanBean clan = ClanBeanBuilder.create().defaultValues().get();
    when(playerService.getCurrentPlayer()).thenReturn(clan.getLeader());
    instance.setObject(clan);
    assertFalse(instance.isVisible());
  }

  @Test
  public void testInvisibleItemWhenLeaderIsOffline() {
    ClanBean clan = ClanBeanBuilder.create().defaultValues().get();
    PlayerBean player = PlayerBeanBuilder.create().defaultValues().get();
    when(playerService.getCurrentPlayer()).thenReturn(player);
    when(playerService.isOnline(clan.getLeader().getId())).thenReturn(false);
    instance.setObject(clan);
    assertFalse(instance.isVisible());
  }

  @Test
  public void testGetItemText() {
    instance.getItemText();
    verify(i18n).get(any());
  }
}