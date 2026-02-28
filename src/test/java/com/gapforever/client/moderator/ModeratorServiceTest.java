package com.gapforever.client.moderator;

import com.gapforever.client.builders.PlayerBeanBuilder;
import com.gapforever.client.domain.PlayerBean;
import com.gapforever.client.remote.GafServerAccessor;
import com.gapforever.client.test.ServiceTest;
import com.gapforever.client.user.UserService;
import com.faforever.commons.api.dto.MeResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ModeratorServiceTest extends ServiceTest {

  @Mock
  private UserService userService;
  @Mock
  private GafServerAccessor gafServerAccessor;
  @InjectMocks
  private ModeratorService instance;

  @Test
  public void testGetPermissions() throws Exception {
    when(userService.getOwnUser()).thenReturn(new MeResult());
    instance.getPermissions();
    verify(userService).getOwnUser();
  }

  @Test
  public void testClosePlayersGame() throws Exception {
    PlayerBean player = PlayerBeanBuilder.create().defaultValues().get();
    instance.closePlayersGame(player);
    verify(gafServerAccessor).closePlayersGame(player.getId());
  }

  @Test
  public void testClosePlayersLobby() throws Exception {
    PlayerBean player = PlayerBeanBuilder.create().defaultValues().get();
    instance.closePlayersLobby(player);
    verify(gafServerAccessor).closePlayersLobby(player.getId());
  }

  @Test
  public void testBroadcast() throws Exception {
    instance.broadcastMessage("player");
    verify(gafServerAccessor).broadcastMessage("player");
  }
}
