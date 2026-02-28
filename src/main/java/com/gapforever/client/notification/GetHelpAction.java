package com.gapforever.client.notification;

import com.gapforever.client.i18n.I18n;
import com.gapforever.client.reporting.ReportingService;

public class GetHelpAction extends Action {

  public GetHelpAction(I18n i18n, ReportingService reportingService) {
    super(i18n.get("getHelp"), Type.OK_STAY, event -> reportingService.getHelp());
  }
}
