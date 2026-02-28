package com.gapforever.client.player;

import com.gapforever.client.fx.Controller;
import com.gapforever.client.fx.JavaFxUtil;
import com.gapforever.client.i18n.I18n;
import com.gapforever.client.util.TimeService;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@Component
@RequiredArgsConstructor
public class PlayerRatingChartTooltipController implements Controller<Node> {

  private final TimeService timeService;
  private final I18n i18n;

  public Pane root;
  public Label dateLabel;
  public Label ratingLabel;

  @Override
  public Node getRoot() {
    return root;
  }

  public void setDateAndRating(long dateValueInSec, int rating) {
    JavaFxUtil.runLater(() -> {
      dateLabel.setText(timeService.asDate(Instant.ofEpochSecond(dateValueInSec)));
      ratingLabel.setText(i18n.number(rating));
    });
  }

  public void clear() {
    JavaFxUtil.runLater(() -> {
      dateLabel.setText("");
      ratingLabel.setText("");
    });
  }
}
