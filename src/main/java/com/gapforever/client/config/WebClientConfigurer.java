package com.gapforever.client.config;

import com.gapforever.client.api.JsonApiReader;
import com.gapforever.client.api.JsonApiWriter;
import io.netty.resolver.DefaultAddressResolverGroup;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.reactive.function.client.WebClientCustomizer;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

@Component
@RequiredArgsConstructor
public class WebClientConfigurer implements WebClientCustomizer {
  private final JsonApiWriter jsonApiWriter;
  private final JsonApiReader jsonApiReader;
  private final ClientProperties clientProperties;

  @Override
  public void customize(WebClient.Builder webClientBuilder) {
    webClientBuilder.defaultHeader("User-Agent", clientProperties.getUserAgent())
        .clientConnector(new ReactorClientHttpConnector(HttpClient.newConnection()
            .resolver(DefaultAddressResolverGroup.INSTANCE)))
        .codecs(clientCodecConfigurer -> {
          clientCodecConfigurer.customCodecs().register(jsonApiReader);
          clientCodecConfigurer.customCodecs().register(jsonApiWriter);
        });
  }
}
