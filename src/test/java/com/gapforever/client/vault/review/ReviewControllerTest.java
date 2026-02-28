package com.gapforever.client.vault.review;

import com.gapforever.client.builders.MapBeanBuilder;
import com.gapforever.client.builders.MapVersionBeanBuilder;
import com.gapforever.client.builders.MapVersionReviewBeanBuilder;
import com.gapforever.client.builders.PlayerBeanBuilder;
import com.gapforever.client.domain.MapBean;
import com.gapforever.client.domain.MapVersionBean;
import com.gapforever.client.domain.MapVersionReviewBean;
import com.gapforever.client.i18n.I18n;
import com.gapforever.client.player.PlayerService;
import com.gapforever.client.test.UITest;
import javafx.beans.property.SimpleFloatProperty;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

public class ReviewControllerTest extends UITest {

  @InjectMocks
  private ReviewController<MapVersionReviewBean> instance;

  @Mock
  private I18n i18n;
  @Mock
  private PlayerService playerService;
  @Mock
  private StarsController starsController;
  @Mock
  private StarController starController;

  @BeforeEach
  public void setUp() throws Exception {
    when(playerService.getCurrentPlayer()).thenReturn(PlayerBeanBuilder.create().defaultValues().get());
    when(starsController.valueProperty()).thenReturn(new SimpleFloatProperty());

    loadFxml("theme/vault/review/review.fxml", param -> {
      if (param == StarsController.class) {
        return starsController;
      }
      if (param == StarController.class) {
        return starController;
      }
      return instance;
    });
  }

  @Test
  public void testSetReviewWithVersion() throws Exception {
    when(i18n.get("review.currentVersion")).thenReturn("current");
    MapBean map = MapBeanBuilder.create().defaultValues().get();
    MapVersionBean mapVersion = MapVersionBeanBuilder.create().defaultValues().map(map).get();
    map.setLatestVersion(mapVersion);
    MapVersionReviewBean review = MapVersionReviewBeanBuilder.create().defaultValues().mapVersion(mapVersion).get();

    runOnFxThreadAndWait(() -> instance.setReview(review));

    assertTrue(instance.versionLabel.isVisible());
    assertEquals("current", instance.versionLabel.getText());
  }

  @Test
  public void testSetReviewNoVersion() throws Exception {
    MapBean map = MapBeanBuilder.create().defaultValues().get();
    MapVersionBean mapVersion = MapVersionBeanBuilder.create().defaultValues().map(map).version(null).get();
    map.setLatestVersion(mapVersion);
    MapVersionReviewBean review = MapVersionReviewBeanBuilder.create().defaultValues().mapVersion(mapVersion).get();

    runOnFxThreadAndWait(() -> instance.setReview(review));

    assertFalse(instance.versionLabel.isVisible());
  }

  @Test
  public void testGetRoot() throws Exception {
    assertThat(instance.getRoot(), is(instance.ownReviewRoot));
    assertThat(instance.getRoot().getParent(), is(nullValue()));
  }
}
