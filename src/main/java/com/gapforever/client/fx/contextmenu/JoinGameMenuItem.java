package com.gapforever.client.fx.contextmenu;

import com.gapforever.client.domain.GameBean;
import com.gapforever.client.domain.PlayerBean;
import com.gapforever.client.game.JoinGameHelper;
import com.gapforever.client.game.PlayerStatus;
import com.gapforever.client.i18n.I18n;
import com.gapforever.client.player.SocialStatus;
import com.gapforever.client.util.Assert;
import com.faforever.commons.lobby.GameType;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import static com.gapforever.client.player.SocialStatus.SELF;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@RequiredArgsConstructor
public class JoinGameMenuItem extends AbstractMenuItem<PlayerBean> {

  private final I18n i18n;
  private final JoinGameHelper joinGameHelper;

  @Override
  protected void onClicked() {
    Assert.checkNullIllegalState(object, "no player has been set");
    joinGameHelper.join(object.getGame());
  }

  @Override
  protected boolean isItemVisible() {
    if (object == null) {
      return false;
    }
    SocialStatus socialStatus = object.getSocialStatus();
    PlayerStatus playerStatus = object.getStatus();
    GameBean game = object.getGame();
    return socialStatus != SELF && (playerStatus == PlayerStatus.LOBBYING || playerStatus == PlayerStatus.HOSTING)
        && game != null && game.getGameType() != GameType.MATCHMAKER;
  }

  @Override
  protected String getItemText() {
    return i18n.get("chat.userContext.joinGame");
  }
}
