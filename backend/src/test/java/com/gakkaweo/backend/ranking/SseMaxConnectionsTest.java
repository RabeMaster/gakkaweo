package com.gakkaweo.backend.ranking;

import static org.assertj.core.api.Assertions.assertThat;

import com.gakkaweo.backend.ranking.sse.SseConnectionManager;
import com.gakkaweo.backend.support.IntegrationTestBase;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;

@DisplayName("SSE 최대 연결 제한 통합 테스트")
@TestPropertySource(
    properties = {
      "app.sse.max-connections=124",
      "app.sse.max-connections-per-ip=120",
      "app.rate-limit.sse-per-minute=1000",
      "server.forward-headers-strategy=native"
    })
class SseMaxConnectionsTest extends IntegrationTestBase {

  @Autowired SseConnectionManager sseConnectionManager;

  private final HttpClient client =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
  private final List<InputStream> streams = new CopyOnWriteArrayList<>();

  @AfterEach
  void 연결_정리() throws Exception {
    closeStreams();
    client.close();
  }

  @Test
  @DisplayName("60개 정상 연결과 재연결 중첩 120개를 허용하고 IP 및 전체 상한을 지킨다")
  void IP별_전체_연결_상한과_반납() throws Exception {
    for (int i = 0; i < 60; i++) {
      assertThat(connect("192.0.2.1").statusCode()).isEqualTo(200);
    }
    assertThat(sseConnectionManager.getConnectionCount()).isEqualTo(60);

    for (int i = 0; i < 60; i++) {
      assertThat(connect("192.0.2.1").statusCode()).isEqualTo(200);
    }
    assertThat(sseConnectionManager.getConnectionCount()).isEqualTo(120);
    assertRejected(connect("192.0.2.1"));

    for (int i = 0; i < 4; i++) {
      assertThat(connect("192.0.2.2").statusCode()).isEqualTo(200);
    }
    assertThat(sseConnectionManager.getConnectionCount()).isEqualTo(124);
    assertRejected(connect("192.0.2.3"));

    closeStreams();
    assertThat(connect("192.0.2.1").statusCode()).isEqualTo(200);
    assertThat(sseConnectionManager.getConnectionCount()).isEqualTo(1);
  }

  @Test
  @DisplayName("같은 IP의 마지막 슬롯을 동시에 요청해도 하나만 등록된다")
  void 동시_등록_IP_상한() throws Exception {
    for (int i = 0; i < 119; i++) {
      assertThat(connect("192.0.2.1").statusCode()).isEqualTo(200);
    }

    List<CompletableFuture<HttpResponse<InputStream>>> pending = new ArrayList<>();
    for (int i = 0; i < 8; i++) {
      pending.add(connectAsync("192.0.2.1"));
    }
    List<Integer> statuses = new ArrayList<>();
    for (CompletableFuture<HttpResponse<InputStream>> future : pending) {
      statuses.add(future.get(10, TimeUnit.SECONDS).statusCode());
    }
    assertThat(statuses).filteredOn(status -> status == 200).hasSize(1);
    assertThat(statuses).filteredOn(status -> status == 503).hasSize(7);
    assertThat(sseConnectionManager.getConnectionCount()).isEqualTo(120);
  }

  private HttpResponse<InputStream> connect(String ip) throws Exception {
    return connectAsync(ip).get(10, TimeUnit.SECONDS);
  }

  private CompletableFuture<HttpResponse<InputStream>> connectAsync(String ip) {
    HttpRequest request =
        HttpRequest.newBuilder(URI.create(url("/ranking/stream")))
            .header("X-Forwarded-For", ip)
            .GET()
            .build();
    return client
        .sendAsync(request, HttpResponse.BodyHandlers.ofInputStream())
        .thenApply(
            response -> {
              streams.add(response.body());
              return response;
            });
  }

  private void assertRejected(HttpResponse<InputStream> response) throws Exception {
    assertThat(response.statusCode()).isEqualTo(503);
    assertThat(new String(response.body().readAllBytes(), StandardCharsets.UTF_8))
        .contains("SSE_MAX_CONNECTIONS");
  }

  private void closeStreams() throws Exception {
    for (InputStream stream : streams) {
      stream.close();
    }
    streams.clear();
    Awaitility.await()
        .atMost(Duration.ofSeconds(15))
        .untilAsserted(() -> assertThat(sseConnectionManager.getConnectionCount()).isZero());
  }
}
