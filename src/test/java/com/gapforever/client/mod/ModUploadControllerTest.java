package com.gapforever.client.mod;

import com.gapforever.client.api.GafApiAccessor;
import com.gapforever.client.config.ClientProperties;
import com.gapforever.client.domain.ModVersionBean;
import com.gapforever.client.fx.PlatformService;
import com.gapforever.client.i18n.I18n;
import com.gapforever.client.notification.NotificationService;
import com.gapforever.client.preferences.PreferencesService;
import com.gapforever.client.reporting.ReportingService;
import com.gapforever.client.test.UITest;
import com.google.common.eventbus.EventBus;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;

import java.nio.file.Path;
import java.util.concurrent.ExecutorService;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class ModUploadControllerTest extends UITest {

  @TempDir
  public Path modFolder;

  @InjectMocks
  private ModUploadController instance;

  @Mock
  private ModUploadTask modUploadTask;
  @Mock
  private ModService modService;
  @Mock
  private NotificationService notificationService;
  @Mock
  private ReportingService reportingService;
  @Mock
  private ExecutorService executorService;
  @Mock
  private PlatformService platformService;
  @Spy
  private ClientProperties cLientProperties = new ClientProperties();

  @Mock
  private I18n i18n;
  @Mock
  private EventBus eventBus;
  @Mock
  private PreferencesService preferencesService;
  @Mock
  private GafApiAccessor gafApiAccessor;

  @BeforeEach
  public void setUp() throws Exception {
    doAnswer(invocation -> {
      ((Runnable) invocation.getArgument(0)).run();
      return null;
    }).when(executorService).execute(any());

    modUploadTask = new ModUploadTask(preferencesService, gafApiAccessor, i18n) {
      @Override
      protected Void call() {
        return null;
      }
    };

    loadFxml("theme/vault/mod/mod_upload.fxml", clazz -> instance);
  }

  @Test
  public void testSetModPath() throws Exception {
    when(modService.extractModInfo(any())).thenReturn(new ModVersionBean());

    instance.setModPath(modFolder);

    verify(modService, timeout(3000)).extractModInfo(modFolder);
  }

  @Test
  public void testOnCancelUploadClicked() {
    when(modService.uploadMod(any())).thenReturn(modUploadTask);

    modUploadTask.getFuture().complete(null);

    instance.rulesCheckBox.setSelected(true);
    instance.onUploadClicked();
    instance.onCancelUploadClicked();

    assertThat(modUploadTask.isCancelled(), is(true));
  }

  @Test
  public void testOnUploadClicked() {
    when(modService.uploadMod(any())).thenReturn(modUploadTask);
    modUploadTask.getFuture().complete(null);

    instance.rulesCheckBox.setSelected(true);
    instance.onUploadClicked();

    verify(modService).uploadMod(any());
  }

  @Test
  public void testGetRoot() throws Exception {
    assertThat(instance.getRoot(), is(instance.modUploadRoot));
    assertThat(instance.getRoot().getParent(), is(nullValue()));
  }

  @Test
  public void testNoUploadIfRulesNotChecked() {
    instance.onUploadClicked();
    verifyNoMoreInteractions(modService);
    assertThat(instance.rulesLabel.getStyleClass().contains("bad"), Matchers.is(true));
  }
}
