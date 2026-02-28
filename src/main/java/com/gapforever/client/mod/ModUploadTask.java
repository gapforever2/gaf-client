package com.gapforever.client.mod;

import com.gapforever.client.api.GafApiAccessor;
import com.gapforever.client.i18n.I18n;
import com.gapforever.client.preferences.PreferencesService;
import com.gapforever.client.task.CompletableTask;
import com.gapforever.client.task.ResourceLocks;
import com.gapforever.client.util.Validator;
import com.faforever.commons.io.ByteCountListener;
import com.faforever.commons.io.Zipper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.inject.Inject;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;

import static com.faforever.commons.io.Bytes.formatSize;
import static java.nio.file.Files.createTempFile;
import static java.nio.file.Files.newOutputStream;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@Slf4j
public class ModUploadTask extends CompletableTask<Void> {

  private final PreferencesService preferencesService;
  private final GafApiAccessor gafApiAccessor;
  private final I18n i18n;

  private Path modPath;

  @Inject
  public ModUploadTask(PreferencesService preferencesService, GafApiAccessor gafApiAccessor, I18n i18n) {
    super(Priority.HIGH);

    this.preferencesService = preferencesService;
    this.gafApiAccessor = gafApiAccessor;
    this.i18n = i18n;
  }

  @Override
  protected Void call() throws Exception {
    Validator.notNull(modPath, "modPath must not be null");

    ResourceLocks.acquireUploadLock();
    Path cacheDirectory = preferencesService.getPreferences().getData().getCacheDirectory();
    Files.createDirectories(cacheDirectory);
    Path tmpFile = createTempFile(cacheDirectory, "mod", ".zip");

    try {
      log.debug("Zipping mod `{}` to `{}`", modPath, tmpFile);
      updateTitle(i18n.get("modVault.upload.compressing"));

      Locale locale = i18n.getUserSpecificLocale();
      ByteCountListener byteListener = (written, total) -> {
        updateMessage(i18n.get("bytesProgress", formatSize(written, locale), formatSize(total, locale)));
        updateProgress(written, total);
      };

      try (OutputStream outputStream = newOutputStream(tmpFile)) {
        Zipper.of(modPath)
            .to(outputStream)
            .listener(byteListener)
            .zip();
      }

      log.debug("Uploading mod `{}` as `{}`", modPath, tmpFile);
      updateTitle(i18n.get("modVault.upload.uploading"));

      return gafApiAccessor.uploadFile("/mods/upload", tmpFile, byteListener, Map.of()).block();
    } finally {
      Files.delete(tmpFile);
      ResourceLocks.freeUploadLock();
    }
  }

  public void setModPath(Path modPath) {
    this.modPath = modPath;
  }
}
