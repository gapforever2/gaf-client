package com.gapforever.client.tutorial;

import com.gapforever.client.builders.MapBeanBuilder;
import com.gapforever.client.builders.MapVersionBeanBuilder;
import com.gapforever.client.builders.TutorialBeanBuilder;
import com.gapforever.client.domain.MapVersionBean;
import com.gapforever.client.domain.TutorialBean;
import com.gapforever.client.fx.JavaFxUtil;
import com.gapforever.client.fx.WebViewConfigurer;
import com.gapforever.client.i18n.I18n;
import com.gapforever.client.map.MapService;
import com.gapforever.client.map.MapService.PreviewSize;
import com.gapforever.client.test.UITest;
import javafx.scene.image.Image;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.testfx.util.WaitForAsyncUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class TutorialDetailControllerTest extends UITest {
  @InjectMocks
  private TutorialDetailController instance;
  @Mock
  private I18n i18n;
  @Mock
  private MapService mapService;
  @Mock
  private WebViewConfigurer webViewConfigurer;
  @Mock
  private TutorialService tutorialService;

  @BeforeEach
  public void setUp() throws Exception {
    loadFxml("theme/tutorial_detail.fxml", clazz -> instance);
  }

  @Test
  public void loadExampleTutorial(){
    MapVersionBean mapVersion = MapVersionBeanBuilder.create().defaultValues().map(MapBeanBuilder.create().defaultValues().get()).get();
    TutorialBean tutorial = TutorialBeanBuilder.create().defaultValues().launchable(true).mapVersion(mapVersion).get();

    tutorial.setMapVersion(mapVersion);
    Image image = new Image("http://example.com");
    when(mapService.loadPreview(mapVersion, PreviewSize.LARGE)).thenReturn(image);
    JavaFxUtil.runLater(() -> instance.setTutorial(tutorial));
    WaitForAsyncUtils.waitForFxEvents();
    verify(mapService).loadPreview(mapVersion, PreviewSize.LARGE);
    assertEquals(instance.mapImage.getImage(),image);
    assertEquals(instance.titleLabel.getText(),tutorial.getTitle());
    assertTrue(instance.mapContainer.isVisible());
  }
}