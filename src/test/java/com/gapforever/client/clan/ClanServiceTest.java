package com.gapforever.client.clan;

import com.gapforever.client.api.GafApiAccessor;
import com.gapforever.client.builders.ClanBeanBuilder;
import com.gapforever.client.domain.ClanBean;
import com.gapforever.client.mapstruct.ClanMapper;
import com.gapforever.client.mapstruct.CycleAvoidingMappingContext;
import com.gapforever.client.mapstruct.MapperSetup;
import com.gapforever.client.test.ElideMatchers;
import com.gapforever.client.test.ServiceTest;
import com.faforever.commons.api.elide.ElideEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;

import static com.faforever.commons.api.elide.ElideNavigator.qBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ClanServiceTest extends ServiceTest {

  @Mock
  private GafApiAccessor gafApiAccessor;

  @Spy
  private ClanMapper clanMapper = Mappers.getMapper(ClanMapper.class);
  @InjectMocks
  private ClanService instance;

  @BeforeEach
  public void setUp() throws Exception {
    MapperSetup.injectMappers(clanMapper);
  }

  @Test
  public void testGetClanByTag() throws Exception {
    ClanBean clan = ClanBeanBuilder.create().defaultValues().get();
    Flux<ElideEntity> resultFlux = Flux.just(clanMapper.map(clan, new CycleAvoidingMappingContext()));
    when(gafApiAccessor.getMany(any())).thenReturn(resultFlux);
    assertEquals(clan, instance.getClanByTag("test").join().get());
    verify(gafApiAccessor).getMany(argThat(ElideMatchers.hasFilter(qBuilder().string("tag").eq("test"))));
    verify(gafApiAccessor).getMany(argThat(ElideMatchers.hasPageSize(1)));
  }
}
