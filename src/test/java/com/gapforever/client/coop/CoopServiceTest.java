package com.gapforever.client.coop;

import com.gapforever.client.api.GafApiAccessor;
import com.gapforever.client.builders.CoopMissionBeanBuilder;
import com.gapforever.client.builders.CoopResultBeanBuilder;
import com.gapforever.client.domain.CoopMissionBean;
import com.gapforever.client.domain.CoopResultBean;
import com.gapforever.client.mapstruct.CoopMapper;
import com.gapforever.client.mapstruct.CycleAvoidingMappingContext;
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


public class CoopServiceTest extends ServiceTest {

  @InjectMocks
  private CoopService instance;

  @Mock
  private GafApiAccessor gafApiAccessor;

  @Spy
  private final CoopMapper coopMapper = Mappers.getMapper(CoopMapper.class);

  @BeforeEach
  public void setUp() throws Exception {
    MapperSetup.injectMappers(coopMapper);

    instance = new CoopService(gafApiAccessor, coopMapper);
  }

  @Test
  public void testGetCoopMaps() throws Exception {
    CoopMissionBean coopMissionBean = CoopMissionBeanBuilder.create().defaultValues().get();

    Flux<ElideEntity> resultFlux = Flux.just(coopMapper.map(coopMissionBean, new CycleAvoidingMappingContext()));
    when(gafApiAccessor.getMany(any())).thenReturn(resultFlux);
    List<CoopMissionBean> results = instance.getMissions().join();
    verify(gafApiAccessor).getMany(argThat(ElideMatchers.hasPageSize(1000)));
    assertThat(results, contains(coopMissionBean));
  }

  @Test
  public void testGetLeaderboard() throws Exception {
    CoopResultBean coopResultBean = CoopResultBeanBuilder.create().defaultValues().get();

    Flux<ElideEntity> resultFlux = Flux.just(coopMapper.map(coopResultBean, new CycleAvoidingMappingContext()));
    when(gafApiAccessor.getMany(any())).thenReturn(resultFlux);
    CoopMissionBean mission = CoopMissionBeanBuilder.create().defaultValues().get();
    List<CoopResultBean> results = instance.getLeaderboard(mission, 2).join();
    verify(gafApiAccessor).getMany(argThat(ElideMatchers.hasPageSize(1000)));
    verify(gafApiAccessor).getMany(argThat(ElideMatchers.hasFilter(qBuilder().intNum("mission").eq(mission.getId())
        .and().intNum("playerCount").eq(2))));
    verify(gafApiAccessor).getMany(argThat(ElideMatchers.hasSort("duration", true)));
    assertThat(results, contains(coopResultBean));
  }
}
