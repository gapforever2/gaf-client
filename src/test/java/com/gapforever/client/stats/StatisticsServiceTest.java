package com.gapforever.client.stats;

import com.gapforever.client.api.GafApiAccessor;
import com.gapforever.client.builders.LeaderboardBeanBuilder;
import com.gapforever.client.builders.LeaderboardRatingJournalBeanBuilder;
import com.gapforever.client.builders.PlayerBeanBuilder;
import com.gapforever.client.domain.LeaderboardBean;
import com.gapforever.client.domain.LeaderboardRatingJournalBean;
import com.gapforever.client.domain.PlayerBean;
import com.gapforever.client.mapstruct.CycleAvoidingMappingContext;
import com.gapforever.client.mapstruct.LeaderboardMapper;
import com.gapforever.client.mapstruct.MapperSetup;
import com.gapforever.client.test.ElideMatchers;
import com.gapforever.client.test.ServiceTest;
import com.faforever.commons.api.elide.ElideEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import reactor.core.publisher.Flux;

import java.util.List;

import static com.faforever.commons.api.elide.ElideNavigator.qBuilder;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class StatisticsServiceTest extends ServiceTest {

  @Mock
  private GafApiAccessor gafApiAccessor;

  @InjectMocks
  private StatisticsService instance;
  private LeaderboardBean leaderboard;
  @Spy
  private LeaderboardMapper leaderboardMapper = Mappers.getMapper(LeaderboardMapper.class);

  @BeforeEach
  public void setUp() throws Exception {
    MapperSetup.injectMappers(leaderboardMapper);
    when(gafApiAccessor.getMaxPageSize()).thenReturn(10000);
    leaderboard = LeaderboardBeanBuilder.create().defaultValues().get();
  }

  @Test
  public void testGetStatisticsForPlayer() throws Exception {
    LeaderboardRatingJournalBean leaderboardRatingJournalBean = LeaderboardRatingJournalBeanBuilder.create().defaultValues().get();
    PlayerBean player = PlayerBeanBuilder.create().defaultValues().username("junit").get();
    Flux<ElideEntity> resultFlux = Flux.just(leaderboardMapper.map(leaderboardRatingJournalBean, new CycleAvoidingMappingContext()));
    when(gafApiAccessor.getMany(any())).thenReturn(resultFlux);
    List<LeaderboardRatingJournalBean> results = instance.getRatingHistory(player, leaderboard).join();
    verify(gafApiAccessor).getMany(argThat(
        ElideMatchers.hasFilter(qBuilder().intNum("gamePlayerStats.player.id").eq(player.getId()).and()
            .intNum("leaderboard.id").eq(leaderboard.getId()))
    ));
    verify(gafApiAccessor).getMany(argThat(ElideMatchers.hasPageSize(10000)));
    assertThat(results, contains(leaderboardRatingJournalBean));
  }
}
