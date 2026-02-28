package com.gapforever.client.units;

import com.gapforever.client.config.ClientProperties;
import com.gapforever.client.config.ClientProperties.UnitDatabase;
import com.gapforever.client.fx.AbstractViewController;
import com.gapforever.client.fx.JavaFxUtil;
import com.gapforever.client.main.event.NavigateEvent;
import com.gapforever.client.preferences.Preferences.UnitDataBaseType;
import com.gapforever.client.preferences.PreferencesService;
import com.google.common.base.Strings;
import javafx.scene.Node;
import javafx.scene.web.WebView;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@RequiredArgsConstructor
public class UnitsController extends AbstractViewController<Node> {
  private final ClientProperties clientProperties;
  private final PreferencesService preferencesService;
  public WebView unitsRoot;

  @Override
  protected void onDisplay(NavigateEvent navigateEvent) {
    if (Strings.isNullOrEmpty(unitsRoot.getEngine().getLocation())) {
      loadUnitDataBase(preferencesService.getPreferences().getUnitDataBaseType());
      JavaFxUtil.addListener(preferencesService.getPreferences().unitDataBaseTypeProperty(), (observable, oldValue, newValue) -> loadUnitDataBase(newValue));
    }
  }

  private void loadUnitDataBase(UnitDataBaseType newValue) {
    UnitDatabase unitDatabase = clientProperties.getUnitDatabase();
    unitsRoot.getEngine().load(newValue == UnitDataBaseType.SPOOKY ? unitDatabase.getSpookiesUrl() : unitDatabase.getRackOversUrl());
  }

  public Node getRoot() {
    return unitsRoot;
  }

}
