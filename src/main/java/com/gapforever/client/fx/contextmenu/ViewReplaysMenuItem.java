package com.gapforever.client.fx.contextmenu;

import com.gapforever.client.domain.PlayerBean;
import com.gapforever.client.i18n.I18n;
import com.gapforever.client.main.event.ShowUserReplaysEvent;
import com.gapforever.client.util.Assert;
import com.google.common.eventbus.EventBus;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@RequiredArgsConstructor
public class ViewReplaysMenuItem extends AbstractMenuItem<PlayerBean> {

  private final I18n i18n;
  private final EventBus eventBus;

  @Override
  protected void onClicked() {
    Assert.checkNullIllegalState(object, "no player has been set");
    eventBus.post(new ShowUserReplaysEvent(object.getId()));
  }

  @Override
  protected String getStyleIcon() {
    return "search-icon";
  }

  @Override
  protected boolean isItemVisible() {
    return object != null;
  }

  @Override
  protected String getItemText() {
    return i18n.get("chat.userContext.viewReplays");
  }
}
