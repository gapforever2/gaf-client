package com.gapforever.client.game.error;

import com.gapforever.client.exception.MinorNotifiableException;


public class GameCleanupException extends MinorNotifiableException {
  public GameCleanupException(String message, Throwable cause, String i18nKey, Object... i18nArgs) {
    super(message, cause, i18nKey, i18nArgs);
  }
}
