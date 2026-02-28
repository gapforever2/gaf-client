package com.gapforever.client.replay;

import com.gapforever.client.domain.GameBean;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public interface ReplayServer {

  void stop() throws IOException;

  CompletableFuture<Integer> start(int gameId, Supplier<GameBean> onGameInfoFinished);
}
