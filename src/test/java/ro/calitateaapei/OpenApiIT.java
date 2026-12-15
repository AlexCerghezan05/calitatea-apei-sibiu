package ro.calitateaapei;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;

/** C-002: the spec is generated, public, and lists every route of the contract. */
class OpenApiIT extends IntegrationTest {

  @LocalServerPort int port;

  @Test
  void specListsEveryRouteOfTheContract() {
    var spec = new Api(port).get("/api/docs/openapi.json");

    assertThat(spec.statusCode()).isEqualTo(200);
    assertThat(spec.body())
        .contains("\"/api/health\"")
        .contains("\"/api/auth/csrf\"")
        .contains("\"/api/auth/login\"")
        .contains("\"/api/auth/logout\"")
        .contains("\"/api/me\"")
        .contains("\"/api/admin/ping\"");
  }

  @Test
  void swaggerUiIsPublic() {
    Api api = new Api(port);
    var docs = api.get("/api/docs");
    assertThat(docs.statusCode()).isEqualTo(302);

    String location = docs.headers().firstValue("Location").orElseThrow();
    var ui = api.get(location.replaceFirst("^https?://[^/]+", ""));

    assertThat(ui.statusCode()).isEqualTo(200);
    assertThat(ui.body()).contains("swagger-ui");
  }
}
