package com.gapforever.client.tutorial;

import com.gapforever.client.api.GafApiAccessor;
import com.gapforever.client.builders.TutorialCategoryBeanBuilder;
import com.gapforever.client.domain.TutorialCategoryBean;
import com.gapforever.client.game.GameService;
import com.gapforever.client.mapstruct.CycleAvoidingMappingContext;
import com.gapforever.client.mapstruct.MapperSetup;
import com.gapforever.client.mapstruct.TutorialMapper;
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

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TutorialServiceTest extends ServiceTest {

  @Mock
  private GafApiAccessor gafApiAccessor;
  @Mock
  private GameService gameService;
  @Spy
  private final TutorialMapper tutorialMapper = Mappers.getMapper(TutorialMapper.class);
  @InjectMocks
  private TutorialService instance;

  @BeforeEach
  public void setUp() throws Exception {
    MapperSetup.injectMappers(tutorialMapper);
  }

  @Test
  public void testGetTutorialCategories() throws Exception {
    TutorialCategoryBean tutorialCategoryBean = TutorialCategoryBeanBuilder.create().defaultValues().get();
    Flux<ElideEntity> resultFlux = Flux.just(tutorialMapper.map(tutorialCategoryBean, new CycleAvoidingMappingContext()));
    when(gafApiAccessor.getMany(any())).thenReturn(resultFlux);
    List<TutorialCategoryBean> results = instance.getTutorialCategories().join();
    verify(gafApiAccessor).getMany(argThat(ElideMatchers.hasPageSize(1000)));
    assertThat(results, contains(tutorialCategoryBean));
  }
}
