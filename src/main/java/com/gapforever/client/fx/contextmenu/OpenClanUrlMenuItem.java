package com.gapforever.client.fx.contextmenu;

import com.gapforever.client.domain.ClanBean;
import com.gapforever.client.fx.PlatformService;
import com.gapforever.client.i18n.I18n;
import com.gapforever.client.util.Assert;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@RequiredArgsConstructor
public class OpenClanUrlMenuItem extends AbstractMenuItem<ClanBean> {

  private final I18n i18n;
  private final PlatformService platformService;

  @Override
  protected void onClicked() {
    Assert.checkNullIllegalState(object, "no clan has been set");
    platformService.showDocument(object.getWebsiteUrl());
  }

  @Override
  protected boolean isItemVisible() {
    return object != null && StringUtils.isNotBlank(object.getWebsiteUrl());
  }

  @Override
  protected String getItemText() {
    return i18n.get("clan.visitPage");
  }
}
