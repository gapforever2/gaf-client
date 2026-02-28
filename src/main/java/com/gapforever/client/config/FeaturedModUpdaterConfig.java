package com.gapforever.client.config;

import com.gapforever.client.mod.ModService;
import com.gapforever.client.notification.NotificationService;
import com.gapforever.client.patch.GameUpdater;
import com.gapforever.client.patch.GameUpdaterImpl;
import com.gapforever.client.patch.SimpleHttpFeaturedModUpdater;
import com.gapforever.client.preferences.PreferencesService;
import com.gapforever.client.task.TaskService;
import lombok.AllArgsConstructor;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@AllArgsConstructor
public class FeaturedModUpdaterConfig {

  private final ModService modService;
  private final ApplicationContext applicationContext;
  private final TaskService taskService;
  private final SimpleHttpFeaturedModUpdater httpFeaturedModUpdater;
  private final PreferencesService preferencesService;

  @Bean
  GameUpdater gameUpdater() {
    return new GameUpdaterImpl(modService, applicationContext, taskService, preferencesService)
        .addFeaturedModUpdater(httpFeaturedModUpdater);
  }
}
