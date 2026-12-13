package com.gakkaweo.backend.ratelimit;

import static org.assertj.core.api.Assertions.assertThat;

import com.gakkaweo.backend.auth.dto.LoginRequest;
import com.gakkaweo.backend.domain.member.entity.Member;
import com.gakkaweo.backend.game.dto.GuessRequest;
import com.gakkaweo.backend.ratelimit.filter.BucketStore;
import com.gakkaweo.backend.ratelimit.filter.EndpointGroup;
import com.gakkaweo.backend.support.IntegrationTestBase;
import io.github.bucket4j.Bucket;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.TestPropertySource;

@DisplayName("Rate Limit 통합 테스트")
@TestPropertySource(
    properties = {
      "app.rate-limit.auth-per-minute=3",
      "app.rate-limit.guess-per-minute=3",
      "app.rate-limit.guess-ip-per-minute=5",
      "server.forward-headers-strategy=native"
    })
class RateLimitIntegrationTest extends IntegrationTestBase {

  @Autowired BucketStore bucketStore;

  @BeforeEach
  @AfterEach
  void 버킷_초기화() {
    bucketStore.clearAllBuckets();
  }

  @Test
  @DisplayName("auth 엔드포인트 - 3회 이후 429 + Retry-After 헤더")
  void 레이트리밋_초과_429() {
    LoginRequest request = new LoginRequest("nonexistent", "wrongpassword");

    for (int i = 0; i < 3; i++) {
      ResponseEntity<String> response =
          restTemplate.postForEntity(url("/auth/login"), request, String.class);
      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    ResponseEntity<String> limited =
        restTemplate.postForEntity(url("/auth/login"), request, String.class);
    assertThat(limited.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
    assertThat(limited.getHeaders().getFirst("Retry-After")).isNotBlank();
  }

  @Test
  @DisplayName("같은 IP의 계정과 익명은 공통 예산을 공유하고 다른 IP는 분리된다")
  void 추측_IP_공통_예산() {
    UUID sentenceId = testAuthHelper.createTodaySentence("오늘의 정답 문장").getPublicId();
    HttpHeaders first = testAuthHelper.cookieHeaderFor(testAuthHelper.createMember());
    HttpHeaders second = testAuthHelper.cookieHeaderFor(testAuthHelper.createMember());

    assertThat(
            guess(sentenceId, first, "192.0.2.1").getHeaders().getFirst("X-Rate-Limit-Remaining"))
        .isEqualTo("2");
    assertThat(guess(sentenceId, first, "192.0.2.1").getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(guess(sentenceId, first, "192.0.2.1").getStatusCode()).isEqualTo(HttpStatus.OK);
    assertLimited(guess(sentenceId, first, "192.0.2.1"));

    assertThat(
            guess(sentenceId, second, "192.0.2.1").getHeaders().getFirst("X-Rate-Limit-Remaining"))
        .isEqualTo("1");
    assertThat(guess(sentenceId, new HttpHeaders(), "192.0.2.1").getStatusCode())
        .isEqualTo(HttpStatus.OK);
    assertLimited(guess(sentenceId, second, "192.0.2.1"));
    assertLimited(guess(sentenceId, new HttpHeaders(), "192.0.2.1"));

    assertThat(guess(sentenceId, new HttpHeaders(), "192.0.2.2").getStatusCode())
        .isEqualTo(HttpStatus.OK);
    assertLimited(guess(sentenceId, first, "192.0.2.2"));
  }

  @Test
  @DisplayName("계정의 마지막 토큰 사용 후 IP 제한에 걸리면 계정 대기시간까지 안내한다")
  void 개인_마지막_토큰_IP_거절_대기시간() {
    UUID sentenceId = testAuthHelper.createTodaySentence("오늘의 정답 문장").getPublicId();
    Member member = testAuthHelper.createMember();
    HttpHeaders cookies = testAuthHelper.cookieHeaderFor(member);
    Bucket accountBucket =
        bucketStore.resolveBucket(EndpointGroup.GUESS, member.getPublicId().toString());
    Bucket ipBucket = bucketStore.resolveGuessIpBucket("192.0.2.1");
    assertThat(accountBucket.tryConsume(2)).isTrue();
    assertThat(ipBucket.tryConsume(5)).isTrue();

    ResponseEntity<String> response = guess(sentenceId, cookies, "192.0.2.1");

    assertLimited(response);
    assertThat(accountBucket.getAvailableTokens()).isZero();
    // 개인 대기시간(20초)이 IP 대기시간(12초)보다 길다.
    assertThat(Long.parseLong(response.getHeaders().getFirst("Retry-After")))
        .isGreaterThan(12)
        .isLessThanOrEqualTo(20);
  }

  private ResponseEntity<String> guess(UUID sentenceId, HttpHeaders cookies, String ip) {
    HttpHeaders headers = new HttpHeaders();
    headers.putAll(cookies);
    headers.set("X-Forwarded-For", ip);
    return restTemplate.postForEntity(
        url("/daily/guess"),
        new HttpEntity<>(new GuessRequest(sentenceId, "정답과 다른 추측 문장"), headers),
        String.class);
  }

  private void assertLimited(ResponseEntity<String> response) {
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
    assertThat(response.getBody()).contains("RATE_LIMIT_EXCEEDED");
    assertThat(response.getHeaders().getFirst("Retry-After")).isNotBlank();
  }
}
