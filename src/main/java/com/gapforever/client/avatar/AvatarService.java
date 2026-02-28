package com.gapforever.client.avatar;

import com.gapforever.client.avatar.event.AvatarChangedEvent;
import com.gapforever.client.domain.AvatarBean;
import com.gapforever.client.mapstruct.AvatarMapper;
import com.gapforever.client.mapstruct.CycleAvoidingMappingContext;
import com.gapforever.client.remote.AssetService;
import com.gapforever.client.remote.GafServerAccessor;
import com.google.common.eventbus.EventBus;
import javafx.scene.image.Image;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static com.gapforever.client.config.CacheNames.AVATARS;

@Lazy
@Service
@RequiredArgsConstructor
public class AvatarService implements InitializingBean {

  private final GafServerAccessor gafServerAccessor;
  private final AssetService assetService;
  private final EventBus eventBus;
  private final AvatarMapper avatarMapper;

  @Cacheable(value = AVATARS, sync = true)
  public Image loadAvatar(AvatarBean avatar) {
    if (avatar == null) {
      return null;
    }
    return assetService.loadAndCacheImage(avatar.getUrl(), Path.of("avatars"));
  }

  public CompletableFuture<List<AvatarBean>> getAvailableAvatars() {
    return gafServerAccessor.getAvailableAvatars()
        .thenApply(dto -> avatarMapper.mapDtos(dto, new CycleAvoidingMappingContext()));
  }

  public void changeAvatar(AvatarBean avatar) {
    gafServerAccessor.selectAvatar(avatar.getUrl());
    eventBus.post(new AvatarChangedEvent(avatar));
  }

  @Override
  public void afterPropertiesSet() throws Exception {
    eventBus.register(this);
  }
}
