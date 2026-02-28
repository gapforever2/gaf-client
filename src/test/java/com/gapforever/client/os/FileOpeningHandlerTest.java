package com.gapforever.client.os;

import com.gapforever.client.net.ConnectionState;
import com.gapforever.client.notification.NotificationService;
import com.gapforever.client.replay.ReplayService;
import com.gapforever.client.test.ServiceTest;
import com.gapforever.client.user.UserService;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import org.apache.commons.compress.compressors.CompressorException;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.DefaultApplicationArguments;

import java.io.IOException;
import java.nio.file.Path;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

public class FileOpeningHandlerTest extends ServiceTest {

  @Mock
  private ReplayService replayService;
  @Mock
  private NotificationService notificationService;
  @Mock
  private UserService userService;

  @InjectMocks
  private FileOpeningHandler instance;

  @Test
  public void testRunLocalReplay() throws IOException, CompressorException {
    ObjectProperty<ConnectionState> connectionState = new SimpleObjectProperty<>(ConnectionState.DISCONNECTED);
    when(userService.connectionStateProperty()).thenReturn(connectionState);

    ApplicationArguments args = new DefaultApplicationArguments("foo.gafreplay");
    instance.run(args);
    verifyNoInteractions(replayService);

    connectionState.set(ConnectionState.CONNECTED);
    verify(replayService).runReplayFile(Path.of("foo.gafreplay"));
  }
}
