package com.gapforever.client.map.event;

import com.gapforever.client.domain.MapVersionBean;

public class MapUploadedEvent {
  private MapVersionBean mapInfo;

  public MapUploadedEvent(MapVersionBean mapBean) {
    this.mapInfo = mapBean;
  }

  public MapVersionBean getMapInfo() {
    return mapInfo;
  }
}
