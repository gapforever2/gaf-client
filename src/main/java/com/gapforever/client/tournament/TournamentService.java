package com.gapforever.client.tournament;

import com.gapforever.client.api.GafApiAccessor;
import com.gapforever.client.domain.TournamentBean;
import com.gapforever.client.mapstruct.CycleAvoidingMappingContext;
import com.gapforever.client.mapstruct.TournamentMapper;
import com.faforever.commons.api.dto.Tournament;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Lazy
@Service
@Slf4j
@RequiredArgsConstructor
public class TournamentService {
  private final GafApiAccessor gafApiAccessor;
  private final TournamentMapper tournamentMapper;

  public CompletableFuture<List<TournamentBean>> getAllTournaments() {
    return gafApiAccessor.getMany(Tournament.class, "/challonge/v1/tournaments.json", 100, Map.of())
        .map(dto -> tournamentMapper.map(dto, new CycleAvoidingMappingContext()))
        .collectList()
        .toFuture();
  }
}
