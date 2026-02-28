package com.gapforever.client.fx.contextmenu;

import com.gapforever.client.domain.PlayerBean;
import com.gapforever.client.i18n.I18n;
import com.gapforever.client.player.PlayerService;
import com.gapforever.client.player.SocialStatus;
import com.gapforever.client.util.Assert;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import static com.gapforever.client.player.SocialStatus.FOE;
import static com.gapforever.client.player.SocialStatus.FRIEND;
import static com.gapforever.client.player.SocialStatus.SELF;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@RequiredArgsConstructor
public class AddFriendMenuItem extends AbstractMenuItem<PlayerBean> {

  private final PlayerService playerService;
  private final I18n i18n;

  @Override
  protected void onClicked() {
    Assert.checkNullIllegalState(object, "No player has been set");
    if (object.getSocialStatus() == FOE) {
      playerService.removeFoe(object);
    }
    playerService.addFriend(object);
  }

  @Override
  protected boolean isItemVisible() {
    if (object == null) {
      return false;
    }
    SocialStatus status = object.getSocialStatus();
    return status != FRIEND && status != SELF;
  }

  @Override
  protected String getItemText() {
    return i18n.get("chat.userContext.addFriend");
  }
}
