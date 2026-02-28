package com.gapforever.client.moderator;

import com.gapforever.client.domain.PlayerBean;
import com.gapforever.client.remote.GafServerAccessor;
import com.gapforever.client.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class ModeratorService {
  private final GafServerAccessor gafServerAccessor;
  private final UserService userService;

  public Set<String> getPermissions() {
    return userService.getOwnUser().getPermissions();
  }

  public void closePlayersGame(PlayerBean player) {
    gafServerAccessor.closePlayersGame(player.getId());
  }

  public void closePlayersLobby(PlayerBean player) {
    gafServerAccessor.closePlayersLobby(player.getId());
  }

  public void broadcastMessage(String message) {
    gafServerAccessor.broadcastMessage(message);
  }

}
