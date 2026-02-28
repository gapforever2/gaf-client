package com.gapforever.client.filter.converter;

import com.gapforever.client.domain.FeaturedModBean;
import javafx.util.StringConverter;

public class FeaturedModConverter extends StringConverter<FeaturedModBean> {

  @Override
  public String toString(FeaturedModBean object) {
    return object.getDisplayName();
  }

  @Override
  public FeaturedModBean fromString(String string) {
    throw new UnsupportedOperationException("Not supported");
  }
}
