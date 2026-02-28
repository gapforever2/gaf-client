package com.gapforever.client.game;

import com.gapforever.client.builders.PreferencesBuilder;
import com.gapforever.client.fx.PlatformService;
import com.gapforever.client.i18n.I18n;
import com.gapforever.client.notification.ImmediateNotification;
import com.gapforever.client.notification.NotificationService;
import com.gapforever.client.preferences.Preferences;
import com.gapforever.client.preferences.PreferencesService;
import com.gapforever.client.preferences.tasks.MoveDirectoryTask;
import com.gapforever.client.task.TaskService;
import com.gapforever.client.test.UITest;
import javafx.scene.control.CheckBox;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.context.ApplicationContext;

import java.nio.file.Path;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

public class VaultPathHandlerTest extends UITest {

  @Mock
  private PlatformService platformService;
  @Mock
  private TaskService taskService;
  @Mock
  private ApplicationContext applicationContext;
  @Mock
  private PreferencesService preferencesService;
  @Mock
  private NotificationService notificationService;
  @Mock
  private I18n i18n;

  @InjectMocks
  private VaultPathHandler instance;

  private Preferences preferences;

  @BeforeEach
  public void setUp() throws Exception {
    preferences = PreferencesBuilder.create().defaultValues().get();
    when(preferencesService.getPreferences()).thenReturn(preferences);

    instance.afterPropertiesSet();
  }

  @Test
  public void testOnVaultPathUpdated() {
    MoveDirectoryTask moveDirectoryTask = mock(MoveDirectoryTask.class);
    Path newVaultLocation = Path.of(".");
    when(applicationContext.getBean(MoveDirectoryTask.class)).thenReturn(moveDirectoryTask);

    instance.onVaultPathUpdated(newVaultLocation);

    verify(moveDirectoryTask).setOldDirectory(preferences.getForgedAlliance().getVaultBaseDirectory());
    verify(moveDirectoryTask).setNewDirectory(newVaultLocation);
    verify(notificationService).addNotification(any(ImmediateNotification.class));
  }

  @Test
  public void testVerifyPathAndShowWarning() {
    preferences.getForgedAlliance().setWarnNonAsciiVaultPath(true);
    when(preferencesService.isVaultBasePathInvalidForAscii()).thenReturn(true);

    instance.verifyVaultPathAndShowWarning();

    verify(notificationService).addImmediateWarnNotification(any(), any(), any(), any(CheckBox.class));
  }

  @Test
  public void testVerifyPathAndDoNotShowWarning() {
    preferences.getForgedAlliance().setWarnNonAsciiVaultPath(false);
    when(preferencesService.isVaultBasePathInvalidForAscii()).thenReturn(true);

    instance.verifyVaultPathAndShowWarning();

    verifyNoInteractions(notificationService);
  }
}