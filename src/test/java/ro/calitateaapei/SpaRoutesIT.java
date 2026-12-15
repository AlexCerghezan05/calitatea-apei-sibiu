package ro.calitateaapei;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;

/** The frontend's pages are served as the React app, also when opened directly or reloaded. */
class SpaRoutesIT extends IntegrationTest {

  @LocalServerPort int port;

  @Test
  void theLoginPageServesTheApp() {
    var response = new Api(port).get("/login");
    assertThat(response.statusCode()).isEqualTo(200);
    assertThat(response.headers().firstValue("Content-Type").orElseThrow()).contains("text/html");
    assertThat(response.body()).contains("<div id=\"root\">");
  }

  @Test
  void theHomePageServesTheApp() {
    var response = new Api(port).get("/");
    assertThat(response.statusCode()).isEqualTo(200);
    assertThat(response.body()).contains("<div id=\"root\">");
  }
}
