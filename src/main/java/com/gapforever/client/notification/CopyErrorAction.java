package com.gapforever.client.notification;

import com.gapforever.client.i18n.I18n;
import com.gapforever.client.reporting.ReportingService;

public class CopyErrorAction extends Action {

  public CopyErrorAction(I18n i18n, ReportingService reportingService, Throwable throwable) {
    super(i18n.get("copyError"), Type.OK_STAY, event -> reportingService.copyError(throwable));
  }
}
