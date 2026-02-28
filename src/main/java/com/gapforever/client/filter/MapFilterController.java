package com.gapforever.client.filter;

import com.gapforever.client.domain.MapVersionBean;
import com.gapforever.client.i18n.I18n;
import com.gapforever.client.theme.UiService;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class MapFilterController extends AbstractFilterController<MapVersionBean> {

  public MapFilterController(UiService uiService, I18n i18n) {
    super(uiService, i18n);
  }

  @Override
  protected void build(FilterBuilder<MapVersionBean> filterBuilder) {
    filterBuilder.rangeSlider(i18n.get("game.filter.mapWidth"), 5, 100,
        (range, mapVersion) -> range == AbstractRangeSliderFilterController.NO_CHANGE || range.contains(mapVersion.getSize()
            .getWidthInKm()));

    filterBuilder.rangeSlider(i18n.get("game.filter.mapHeight"), 5, 100,
        (range, mapVersion) -> range == AbstractRangeSliderFilterController.NO_CHANGE || range.contains(mapVersion.getSize()
            .getHeightInKm()));

    filterBuilder.rangeSlider(i18n.get("game.filter.numberOfPlayers"), 1, 16,
        (range, mapVersion) -> range == AbstractRangeSliderFilterController.NO_CHANGE || range.contains(mapVersion.getMaxPlayers()));
  }
}
