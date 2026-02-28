package com.gapforever.client.fx.contextmenu;

import com.gapforever.client.domain.PlayerBean;
import com.gapforever.client.i18n.I18n;
import com.gapforever.client.reporting.ReportDialogController;
import com.gapforever.client.theme.UiService;
import com.gapforever.client.util.Assert;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import static com.gapforever.client.player.SocialStatus.SELF;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@RequiredArgsConstructor
public class ReportPlayerMenuItem extends AbstractMenuItem<PlayerBean> {

  private final I18n i18n;
  private final UiService uiService;

  @Override
  protected void onClicked() {
    Assert.checkNullIllegalState(object, "no player has been set");
    ReportDialogController reportDialogController = uiService.loadFxml("theme/reporting/report_dialog.fxml");
    reportDialogController.setOffender(object);
    reportDialogController.setOwnerWindow(getParentPopup().getOwnerWindow());
    reportDialogController.show();
  }

  @Override
  protected String getStyleIcon() {
    return "assignment-late-icon";
  }

  @Override
  protected boolean isItemVisible() {
    return object != null && object.getSocialStatus() != SELF;
  }

  @Override
  protected String getItemText() {
    return i18n.get("chat.userContext.report");
  }
}
