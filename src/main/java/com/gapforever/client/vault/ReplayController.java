package com.gapforever.client.vault;

import com.gapforever.client.fx.AbstractViewController;
import com.gapforever.client.main.event.NavigateEvent;
import com.gapforever.client.main.event.OpenLiveReplayViewEvent;
import com.gapforever.client.main.event.OpenLocalReplayVaultEvent;
import com.gapforever.client.main.event.OpenOnlineReplayVaultEvent;
import com.gapforever.client.replay.LocalReplayVaultController;
import com.gapforever.client.replay.OnlineReplayVaultController;
import com.gapforever.client.theme.UiService;
import com.gapforever.client.vault.replay.LiveReplayController;
import com.google.common.eventbus.EventBus;
import javafx.scene.Node;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class ReplayController extends AbstractViewController<Node> {

  private final EventBus eventBus;
  private final UiService uiService;

  public TabPane root;

  public OnlineReplayVaultController onlineReplayVaultController;
  public LocalReplayVaultController localReplayVaultController;
  public LiveReplayController liveReplayController;
  public Tab onlineReplayVaultTab;
  public Tab localReplayVaultTab;
  public Tab liveReplayVaultTab;
  private boolean isHandlingEvent;
  private AbstractViewController<?> lastTabController;
  private Tab lastTab;

  public ReplayController(EventBus eventBus, UiService uiService) {
    this.eventBus = eventBus;
    this.uiService = uiService;
  }

  @Override
  public TabPane getRoot() {
    return root;
  }

  @Override
  public void initialize() {
    onlineReplayVaultController = uiService.loadFxml("theme/vault/vault_entity.fxml", OnlineReplayVaultController.class);
    onlineReplayVaultTab.setContent(onlineReplayVaultController.getRoot());
    localReplayVaultController = uiService.loadFxml("theme/vault/vault_entity.fxml", LocalReplayVaultController.class);
    localReplayVaultTab.setContent(localReplayVaultController.getRoot());
    liveReplayController = uiService.loadFxml("theme/vault/replay/live_replays.fxml");
    liveReplayVaultTab.setContent(liveReplayController.getRoot());
    lastTab = onlineReplayVaultTab;
    lastTabController = onlineReplayVaultController;
    root.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
      if (isHandlingEvent) {
        return;
      }

      if (newValue == onlineReplayVaultTab) {
        eventBus.post(new OpenOnlineReplayVaultEvent());
      } else if (newValue == localReplayVaultTab) {
        eventBus.post(new OpenLocalReplayVaultEvent());
      } else if (newValue == liveReplayVaultTab) {
        eventBus.post(new OpenLiveReplayViewEvent());
      }
    });
  }

  @Override
  protected void onDisplay(NavigateEvent navigateEvent) {
    isHandlingEvent = true;

    try {
      if (navigateEvent instanceof OpenOnlineReplayVaultEvent) {
        lastTab = onlineReplayVaultTab;
        lastTabController = onlineReplayVaultController;
      } else if (navigateEvent instanceof OpenLocalReplayVaultEvent) {
        lastTab = localReplayVaultTab;
        lastTabController = localReplayVaultController;
      } else if (navigateEvent instanceof OpenLiveReplayViewEvent) {
        lastTab = liveReplayVaultTab;
        lastTabController = liveReplayController;
      }
      root.getSelectionModel().select(lastTab);
      lastTabController.display(navigateEvent);
    } finally {
      isHandlingEvent = false;
    }
  }
}
