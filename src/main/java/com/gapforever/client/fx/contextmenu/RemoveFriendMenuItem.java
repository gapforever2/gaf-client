package com.gapforever.client.fx.contextmenu;

import com.gapforever.client.domain.PlayerBean;
import com.gapforever.client.i18n.I18n;
import com.gapforever.client.player.PlayerService;
import com.gapforever.client.util.Assert;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import static com.gapforever.client.player.SocialStatus.FRIEND;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@RequiredArgsConstructor
public class RemoveFriendMenuItem extends AbstractMenuItem<PlayerBean> {

  private final I18n i18n;
  private final PlayerService playerService;

  @Override
  protected void onClicked() {
    Assert.checkNullIllegalState(object, "no player has been set");
    playerService.removeFriend(object);
  }

  @Override
  protected String getItemText() {
    return i18n.get("chat.userContext.removeFriend");
  }

  @Override
  protected boolean isItemVisible() {
    return object != null && object.getSocialStatus() == FRIEND;
  }
}
