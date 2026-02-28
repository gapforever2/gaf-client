package com.gapforever.client.tournament;

import com.gapforever.client.domain.TournamentBean;
import com.gapforever.client.theme.UiService;
import javafx.scene.control.ListCell;

public class TournamentItemListCell extends ListCell<TournamentBean> {

  private final TournamentListItemController controller;

  public TournamentItemListCell(UiService uiService) {
    controller = uiService.loadFxml("theme/tournaments/tournament_list_item.fxml");
    setPrefWidth(0);
  }

  @Override
  protected void updateItem(TournamentBean item, boolean empty) {
    super.updateItem(item, empty);
    if (item == null || empty) {
      setText(null);
      setGraphic(null);
      return;
    }

    controller.setTournamentItem(item);
    setGraphic(controller.getRoot());
  }
}
