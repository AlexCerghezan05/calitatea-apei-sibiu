package ro.calitateaapei;

import static org.assertj.core.api.Assertions.assertThat;
import static ro.calitateaapei.TestUsers.loginJson;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.simple.JdbcClient;
import ro.calitateaapei.TestUsers.TestUser;

/** Role × route (D-005, C-002): every route, as vizitator, ABONAT and ADMIN. */
class SecurityMatrixIT extends IntegrationTest {

  @LocalServerPort int port;
  @Autowired JdbcClient jdbc;

  @ParameterizedTest(name = "{0} GET {1} -> {2}")
  @CsvSource({
    "VIZITATOR, /api/health,     200",
    "ABONAT,    /api/health,     200",
    "ADMIN,     /api/health,     200",
    "VIZITATOR, /api/me,         401",
    "ABONAT,    /api/me,         200",
    "ADMIN,     /api/me,         200",
    "VIZITATOR, /api/admin/ping, 401",
    "ABONAT,    /api/admin/ping, 403",
    "ADMIN,     /api/admin/ping, 200",
    "VIZITATOR, /api/docs/openapi.json, 200",
    "ABONAT,    /api/docs/openapi.json, 200",
    "ADMIN,     /api/docs/openapi.json, 200",
  })
  void roleAndRoute(String role, String path, int expected) {
    Api api = new Api(port);
    if (!role.equals("VIZITATOR")) {
      TestUser user = TestUsers.create(jdbc, role);
      assertThat(
              api.postJson("/api/auth/login", loginJson(user.email(), user.password()))
                  .statusCode())
          .isEqualTo(200);
    }
    assertThat(api.get(path).statusCode()).isEqualTo(expected);
  }
}
