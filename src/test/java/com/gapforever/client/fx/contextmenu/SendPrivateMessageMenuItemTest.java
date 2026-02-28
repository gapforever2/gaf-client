package com.gapforever.client.fx.contextmenu;

import com.gapforever.client.builders.PlayerBeanBuilder;
import com.gapforever.client.chat.ChatService;
import com.gapforever.client.chat.InitiatePrivateChatEvent;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class SendPrivateMessageMenuItemTest extends UITest {

  @Mock
  private I18n i18n;
  @Mock
  private EventBus eventBus;
  @Mock
  private PlayerService playerService;
  @Mock
  private ChatService chatService;

  @InjectMocks
  private SendPrivateMessageMenuItem instance;

  @Test
  public void testSendPrivateMessage() {
    PlayerBean ownPlayer = PlayerBeanBuilder.create().defaultValues().username("junit").get();
    when(playerService.getCurrentPlayer()).thenReturn(ownPlayer);
    String username = "junit";

    instance.setObject(username);
    instance.onClicked();

    verify(eventBus).post(any(InitiatePrivateChatEvent.class));
  }

  @Test
  public void testVisibleItemIfPlayerIsNotOwnPlayer() {
    PlayerBean ownPlayer = PlayerBeanBuilder.create().defaultValues().username("own player").get();
    when(playerService.getCurrentPlayer()).thenReturn(ownPlayer);
    when(chatService.userExistsInAnyChannel(anyString())).thenReturn(true);
    String username = "junit";

    instance.setObject(username);

    assertTrue(instance.isVisible());
  }

  @Test
  public void testInvisibleItemIfPlayerIsOwnPlayer() {
    PlayerBean ownPlayer = PlayerBeanBuilder.create().defaultValues().username("own player").get();
    when(playerService.getCurrentPlayer()).thenReturn(ownPlayer);
    when(chatService.userExistsInAnyChannel(anyString())).thenReturn(true);
    String username = "own player";

    instance.setObject(username);

    assertFalse(instance.isVisible());
  }

  @Test
  public void testInvisibleItemIfUsernameIsBlank() {
    PlayerBean ownPlayer = PlayerBeanBuilder.create().defaultValues().username("junit").get();
    when(playerService.getCurrentPlayer()).thenReturn(ownPlayer);
    when(chatService.userExistsInAnyChannel(anyString())).thenReturn(true);
    instance.setObject("");
    assertFalse(instance.isVisible());
  }

  @Test
  public void testInvisibleItemIfUsernameIsNull() {
    PlayerBean ownPlayer = PlayerBeanBuilder.create().defaultValues().username("junit").get();
    when(playerService.getCurrentPlayer()).thenReturn(ownPlayer);
    when(chatService.userExistsInAnyChannel(anyString())).thenReturn(true);
    instance.setObject(null);
    assertFalse(instance.isVisible());
  }

  @Test
  public void testInvisibleItemIfPlayerNotInChat() {
    PlayerBean ownPlayer = PlayerBeanBuilder.create().defaultValues().username("junit").get();
    when(playerService.getCurrentPlayer()).thenReturn(ownPlayer);
    when(chatService.userExistsInAnyChannel(anyString())).thenReturn(false);
    instance.setObject("");
    assertFalse(instance.isVisible());
  }
}