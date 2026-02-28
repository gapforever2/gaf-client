package com.gapforever.client.stats;

import com.gapforever.client.api.GafApiAccessor;
import com.gapforever.client.config.CacheNames;
import com.gapforever.client.domain.LeaderboardBean;
import com.gapforever.client.domain.LeaderboardRatingJournalBean;
import com.gapforever.client.domain.PlayerBean;
import com.gapforever.client.mapstruct.CycleAvoidingMappingContext;
import com.gapforever.client.mapstruct.LeaderboardMapper;
import com.faforever.commons.api.dto.LeaderboardRatingJournal;
import com.faforever.commons.api.elide.ElideNavigator;
import com.faforever.commons.api.elide.ElideNavigatorOnCollection;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static com.faforever.commons.api.elide.ElideNavigator.qBuilder;


@Lazy
@Service
@RequiredArgsConstructor
public class StatisticsService {

  private final GafApiAccessor gafApiAccessor;
  private final LeaderboardMapper leaderboardMapper;

  @Cacheable(value = CacheNames.RATING_HISTORY, sync = true)
  public CompletableFuture<List<LeaderboardRatingJournalBean>> getRatingHistory(PlayerBean player, LeaderboardBean leaderboard) {
    ElideNavigatorOnCollection<LeaderboardRatingJournal> navigator = ElideNavigator.of(LeaderboardRatingJournal.class).collection()
        .setFilter(qBuilder().intNum("gamePlayerStats.player.id").eq(player.getId()).and()
        .intNum("leaderboard.id").eq(leaderboard.getId()))
        .pageSize(gafApiAccessor.getMaxPageSize());
    return gafApiAccessor.getMany(navigator)
        .map(dto -> leaderboardMapper.map(dto, new CycleAvoidingMappingContext()))
        .collectList()
        .toFuture();
  }
}
