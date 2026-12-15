package ro.calitateaapei;

import static org.assertj.core.api.Assertions.assertThat;
import static ro.calitateaapei.TestUsers.loginJson;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.simple.JdbcClient;
import ro.calitateaapei.TestUsers.TestUser;

/** D-005: session cookie, BCrypt, CSRF, role from the server only, logout. */
class LoginIT extends IntegrationTest {

  @LocalServerPort int port;
  @Autowired JdbcClient jdbc;

  @Test
  void csrfEndpointSetsTheXsrfCookie() {
    Api api = new Api(port);
    var response = api.get("/api/auth/csrf");
    assertThat(response.statusCode()).isEqualTo(204);
    assertThat(api.cookie("XSRF-TOKEN")).isNotBlank();
  }

  @Test
  void loginReturnsTheAccountAndAnHttpOnlySecureLaxSessionCookie() {
    TestUser user = TestUsers.create(jdbc, "ABONAT");
    Api api = new Api(port);

    var response = api.postJson("/api/auth/login", loginJson(user.email(), user.password()));

    assertThat(response.statusCode()).isEqualTo(200);
    assertThat(response.body())
        .contains("\"email\":\"" + user.email() + "\"")
        .contains("\"role\":\"ABONAT\"");
    assertThat(Api.setCookies(response, "SESSION"))
        .singleElement()
        .satisfies(cookie ->
            assertThat(cookie).contains("HttpOnly").contains("Secure").contains("SameSite=Lax"));
  }

  @Test
  void sessionIdChangesAtLogin() {
    TestUser user = TestUsers.create(jdbc, "ABONAT");
    Api api = new Api(port);
    api.postJson("/api/auth/login", loginJson(user.email(), user.password()));
    String first = api.cookie("SESSION");

    api.postJson("/api/auth/login", loginJson(user.email(), user.password()));

    assertThat(api.cookie("SESSION")).isNotBlank().isNotEqualTo(first);
  }

  @Test
  void loginWithoutCsrfTokenIs403() {
    TestUser user = TestUsers.create(jdbc, "ABONAT");
    var response =
        new Api(port).postJson("/api/auth/login", loginJson(user.email(), user.password()), false);
    assertThat(response.statusCode()).isEqualTo(403);
  }

  @Test
  void wrongPasswordAndUnknownEmailGiveTheSame401() {
    TestUser user = TestUsers.create(jdbc, "ABONAT");

    var wrongPassword =
        new Api(port).postJson("/api/auth/login", loginJson(user.email(), "gresita"));
    var unknownEmail =
        new Api(port).postJson("/api/auth/login", loginJson("nimeni@test.local", "gresita"));

    assertThat(wrongPassword.statusCode()).isEqualTo(401);
    assertThat(unknownEmail.statusCode()).isEqualTo(401);
    assertThat(wrongPassword.body()).isEqualTo("{\"error\":\"invalid_credentials\"}");
    assertThat(unknownEmail.body()).isEqualTo(wrongPassword.body());
  }

  @Test
  void emailIsNormalizedAtLogin() {
    TestUser user = TestUsers.create(jdbc, "ABONAT");
    var response =
        new Api(port)
            .postJson(
                "/api/auth/login",
                loginJson("  " + user.email().toUpperCase() + " ", user.password()));
    assertThat(response.statusCode()).isEqualTo(200);
  }

  @Test
  void roleSentInTheRequestIsIgnored() {
    TestUser user = TestUsers.create(jdbc, "ABONAT");
    Api api = new Api(port);

    var response =
        api.postJson(
            "/api/auth/login",
            "{\"email\":\""
                + user.email()
                + "\",\"password\":\""
                + user.password()
                + "\",\"role\":\"ADMIN\"}");

    assertThat(response.statusCode()).isEqualTo(200);
    assertThat(response.body()).contains("\"role\":\"ABONAT\"");
    assertThat(api.get("/api/me").body()).contains("\"role\":\"ABONAT\"");
  }

  @Test
  void meIs200WithTheSessionAnd401Without() {
    TestUser user = TestUsers.create(jdbc, "ADMIN");
    Api api = new Api(port);
    assertThat(api.get("/api/me").statusCode()).isEqualTo(401);

    api.postJson("/api/auth/login", loginJson(user.email(), user.password()));
    var me = api.get("/api/me");

    assertThat(me.statusCode()).isEqualTo(200);
    assertThat(me.body())
        .contains("\"email\":\"" + user.email() + "\"")
        .contains("\"role\":\"ADMIN\"");
  }

  @Test
  void logoutEndsTheSession() {
    TestUser user = TestUsers.create(jdbc, "ABONAT");
    Api api = new Api(port);
    api.postJson("/api/auth/login", loginJson(user.email(), user.password()));
    String session = api.cookie("SESSION");

    var logout = api.postJson("/api/auth/logout", "{}");

    assertThat(logout.statusCode()).isEqualTo(204);
    assertThat(api.get("/api/me").statusCode()).isEqualTo(401);
    assertThat(
            jdbc.sql("select count(*) from spring_session where session_id = ?")
                .param(session)
                .query(Integer.class)
                .single())
        .isZero();
  }
}
