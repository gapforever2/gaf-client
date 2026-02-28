package com.gapforever.client.vault.review;

import com.gapforever.client.api.GafApiAccessor;
import com.gapforever.client.domain.MapVersionReviewBean;
import com.gapforever.client.domain.ModVersionReviewBean;
import com.gapforever.client.domain.ReplayReviewBean;
import com.gapforever.client.mapstruct.CycleAvoidingMappingContext;
import com.gapforever.client.mapstruct.ReviewMapper;
import com.faforever.commons.api.dto.GameReview;
import com.faforever.commons.api.dto.MapVersionReview;
import com.faforever.commons.api.dto.ModVersionReview;
import com.faforever.commons.api.elide.ElideNavigator;
import com.faforever.commons.api.elide.ElideNavigatorOnCollection;
import com.faforever.commons.api.elide.ElideNavigatorOnId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class ReviewService {

  private final GafApiAccessor gafApiAccessor;
  private final ReviewMapper reviewMapper;

  public CompletableFuture<Void> saveReplayReview(ReplayReviewBean review) {
    Assert.notNull(review.getPlayer(), "Player must be set");
    Assert.notNull(review.getReplay(), "Game must be set");
    GameReview gameReview = reviewMapper.map(review, new CycleAvoidingMappingContext());
    if (gameReview.getId() == null) {
      ElideNavigatorOnCollection<GameReview> navigator = ElideNavigator.of(gameReview.getGame()).navigateRelationship(GameReview.class, "reviews").collection();
      gameReview.setGame(null);
      return gafApiAccessor.post(navigator, gameReview)
          .map(dto -> reviewMapper.map(dto, new CycleAvoidingMappingContext()))
          .doOnNext(updatedReview -> review.setId(updatedReview.getId()))
          .then()
          .toFuture();
    } else {
      ElideNavigatorOnId<GameReview> endpointBuilder = ElideNavigator.of(gameReview);
      gameReview.setGame(null);
      return gafApiAccessor.patch(endpointBuilder, gameReview)
          .toFuture();
    }

  }

  public CompletableFuture<Void> saveModVersionReview(ModVersionReviewBean review) {
    Assert.notNull(review.getPlayer(), "Player must be set");
    Assert.notNull(review.getModVersion(), "ModVersion must be set");
    ModVersionReview modVersionReview = reviewMapper.map(review, new CycleAvoidingMappingContext());
    if (modVersionReview.getId() == null) {
      ElideNavigatorOnCollection<ModVersionReview> navigator = ElideNavigator.of(modVersionReview.getModVersion()).navigateRelationship(ModVersionReview.class, "reviews").collection();
      modVersionReview.setModVersion(null);
      return gafApiAccessor.post(navigator, modVersionReview)
          .map(dto -> reviewMapper.map(dto, new CycleAvoidingMappingContext()))
          .doOnNext(updatedReview -> review.setId(updatedReview.getId()))
          .then()
          .toFuture();
    } else {
      ElideNavigatorOnId<ModVersionReview> endpointBuilder = ElideNavigator.of(modVersionReview);
      modVersionReview.setModVersion(null);
      return gafApiAccessor.patch(endpointBuilder, modVersionReview)
          .toFuture();
    }
  }

  public CompletableFuture<Void> saveMapVersionReview(MapVersionReviewBean review) {
    Assert.notNull(review.getPlayer(), "Player must be set");
    Assert.notNull(review.getMapVersion(), "MapVersion must be set");
    MapVersionReview mapVersionReview = reviewMapper.map(review, new CycleAvoidingMappingContext());
    if (mapVersionReview.getId() == null) {
      ElideNavigatorOnCollection<MapVersionReview> navigator = ElideNavigator.of(mapVersionReview.getMapVersion()).navigateRelationship(MapVersionReview.class, "reviews").collection();
      mapVersionReview.setMapVersion(null);
      return gafApiAccessor.post(navigator, mapVersionReview)
          .map(dto -> reviewMapper.map(dto, new CycleAvoidingMappingContext()))
          .doOnNext(updatedReview -> review.setId(updatedReview.getId()))
          .then()
          .toFuture();
    } else {
      mapVersionReview.setMapVersion(null);
      ElideNavigatorOnId<MapVersionReview> endpointBuilder = ElideNavigator.of(mapVersionReview);
      return gafApiAccessor.patch(endpointBuilder, mapVersionReview)
          .toFuture();
    }

  }

  public CompletableFuture<Void> deleteGameReview(ReplayReviewBean review) {
    GameReview gameReview = reviewMapper.map(review, new CycleAvoidingMappingContext());
    ElideNavigatorOnId<GameReview> endpointBuilder = ElideNavigator.of(gameReview);
    return gafApiAccessor.delete(endpointBuilder).toFuture();
  }

  public CompletableFuture<Void> deleteMapVersionReview(MapVersionReviewBean review) {
    MapVersionReview mapVersionReview = reviewMapper.map(review, new CycleAvoidingMappingContext());
    ElideNavigatorOnId<MapVersionReview> endpointBuilder = ElideNavigator.of(mapVersionReview);
    return gafApiAccessor.delete(endpointBuilder).toFuture();
  }

  public CompletableFuture<Void> deleteModVersionReview(ModVersionReviewBean review) {
    ModVersionReview modVersionReview = reviewMapper.map(review, new CycleAvoidingMappingContext());
    ElideNavigatorOnId<ModVersionReview> endpointBuilder = ElideNavigator.of(modVersionReview);
    return gafApiAccessor.delete(endpointBuilder).toFuture();
  }
}
