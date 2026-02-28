package com.gapforever.client.clan;

import com.gapforever.client.api.GafApiAccessor;
import com.gapforever.client.config.CacheNames;
import com.gapforever.client.domain.ClanBean;
import com.gapforever.client.mapstruct.ClanMapper;
import com.gapforever.client.mapstruct.CycleAvoidingMappingContext;
import com.faforever.commons.api.dto.Clan;
import com.faforever.commons.api.elide.ElideNavigator;
import com.faforever.commons.api.elide.ElideNavigatorOnCollection;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static com.faforever.commons.api.elide.ElideNavigator.qBuilder;

@Lazy
@Service
@RequiredArgsConstructor
public class ClanService {

  private final GafApiAccessor gafApiAccessor;
  private final ClanMapper clanMapper;

  @Cacheable(value = CacheNames.CLAN, sync = true)
  public CompletableFuture<Optional<ClanBean>> getClanByTag(String tag) {
    ElideNavigatorOnCollection<Clan> navigator = ElideNavigator.of(Clan.class).collection()
        .setFilter(qBuilder().string("tag").eq(tag))
        .pageSize(1);
    return gafApiAccessor.getMany(navigator)
        .next()
        .map(dto -> clanMapper.map(dto, new CycleAvoidingMappingContext()))
        .toFuture()
        .thenApply(Optional::ofNullable);
  }
}


