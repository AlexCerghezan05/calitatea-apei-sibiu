package ro.calitateaapei;

import static org.assertj.core.api.Assertions.assertThat;
import static ro.calitateaapei.TestUsers.loginJson;

import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.simple.JdbcClient;
import ro.calitateaapei.TestUsers.TestUser;

/** D-006: 5 failed logins per normalized email in 15 minutes, then 429 with Retry-After. */
class LoginRateLimitIT extends IntegrationTest {

  @LocalServerPort int port;
  @Autowired JdbcClient jdbc;

  @Test
  void fiveFailuresBlockEvenTheCorrectPassword() {
    TestUser user = TestUsers.create(jdbc, "ABONAT");
    for (int i = 0; i < 5; i++) {
      assertThat(login(user.email(), "gresita").statusCode()).isEqualTo(401);
    }

    var blocked = login(user.email(), user.password());

    assertThat(blocked.statusCode()).isEqualTo(429);
    int retryAfter = Integer.parseInt(blocked.headers().firstValue("Retry-After").orElseThrow());
    assertThat(retryAfter).isBetween(1, 900);
    assertThat(blocked.body())
        .isEqualTo("{\"error\":\"too_many_attempts\",\"retryAfterSeconds\":" + retryAfter + "}");
  }

  @Test
  void fourFailuresDoNotBlock() {
    TestUser user = TestUsers.create(jdbc, "ABONAT");
    for (int i = 0; i < 4; i++) {
      login(user.email(), "gresita");
    }
    assertThat(login(user.email(), user.password()).statusCode()).isEqualTo(200);
  }

  @Test
  void aSuccessfulLoginResetsTheFailureCount() {
    TestUser user = TestUsers.create(jdbc, "ABONAT");
    for (int i = 0; i < 4; i++) {
      assertThat(login(user.email(), "gresita").statusCode()).isEqualTo(401);
    }
    assertThat(login(user.email(), user.password()).statusCode()).isEqualTo(200);

    assertThat(login(user.email(), "gresita").statusCode()).isEqualTo(401);

    assertThat(login(user.email(), user.password()).statusCode()).isEqualTo(200);
  }

  @Test
  void failuresOlderThan15MinutesDoNotCount() {
    TestUser user = TestUsers.create(jdbc, "ABONAT");
    insertFailures(user.email(), 5, "16 minutes");
    assertThat(login(user.email(), user.password()).statusCode()).isEqualTo(200);
  }

  @Test
  void retryAfterIsWhenTheOldestCountedFailureLeavesTheWindow() {
    TestUser user = TestUsers.create(jdbc, "ABONAT");
    insertFailures(user.email(), 5, "14 minutes");

    var blocked = login(user.email(), user.password());

    assertThat(blocked.statusCode()).isEqualTo(429);
    assertThat(Integer.parseInt(blocked.headers().firstValue("Retry-After").orElseThrow()))
        .isBetween(55, 61);
  }

  @Test
  void blockedAttemptsAreNotRecorded() {
    TestUser user = TestUsers.create(jdbc, "ABONAT");
    for (int i = 0; i < 5; i++) {
      login(user.email(), "gresita");
    }
    for (int i = 0; i < 3; i++) {
      assertThat(login(user.email(), "gresita").statusCode()).isEqualTo(429);
    }
    assertThat(failures(user.email())).isEqualTo(5);
  }

  @Test
  void theLimitIsPerNormalizedEmail() {
    TestUser user = TestUsers.create(jdbc, "ABONAT");
    TestUser other = TestUsers.create(jdbc, "ABONAT");
    for (int i = 0; i < 5; i++) {
      login(" " + user.email().toUpperCase(), "gresita");
    }
    assertThat(login(user.email(), user.password()).statusCode()).isEqualTo(429);
    assertThat(login(other.email(), other.password()).statusCode()).isEqualTo(200);
  }

  @Test
  void theLimitComesFromTheDatabaseSoItSurvivesARestart() {
    TestUser user = TestUsers.create(jdbc, "ABONAT");
    insertFailures(user.email(), 5, "1 minute");
    assertThat(login(user.email(), user.password()).statusCode()).isEqualTo(429);
  }

  @Test
  void theIpIsStored() {
    TestUser user = TestUsers.create(jdbc, "ABONAT");
    login(user.email(), "gresita");
    assertThat(
            jdbc.sql("select ip from login_attempts where email = ?")
                .param(user.email())
                .query(String.class)
                .single())
        .isNotBlank();
  }

  private HttpResponse<String> login(String email, String password) {
    return new Api(port).postJson("/api/auth/login", loginJson(email, password));
  }

  private void insertFailures(String email, int count, String age) {
    for (int i = 0; i < count; i++) {
      jdbc.sql(
              "insert into login_attempts (email, ip, attempted_at, succeeded)"
                  + " values (?, '127.0.0.1', now() - cast(? as interval), false)")
          .params(email, age)
          .update();
    }
  }

  private int failures(String email) {
    return jdbc.sql("select count(*) from login_attempts where email = ? and not succeeded")
        .param(email)
        .query(Integer.class)
        .single();
  }
}
