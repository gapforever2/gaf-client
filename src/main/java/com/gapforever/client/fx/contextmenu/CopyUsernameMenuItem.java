package com.gapforever.client.fx.contextmenu;

import com.gapforever.client.i18n.I18n;
import com.gapforever.client.util.Assert;
import com.gapforever.client.util.ClipboardUtil;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@RequiredArgsConstructor
public class CopyUsernameMenuItem extends AbstractMenuItem<String> {

  private final I18n i18n;

  @Override
  protected void onClicked() {
    Assert.checkNullIllegalState(object, "no username has been set");
    ClipboardUtil.copyToClipboard(object);
  }

  @Override
  protected String getStyleIcon() {
    return "copy-icon";
  }

  @Override
  protected boolean isItemVisible() {
    return !StringUtils.isBlank(object);
  }

  @Override
  protected String getItemText() {
    return i18n.get("chat.userContext.copyUsername");
  }
}
