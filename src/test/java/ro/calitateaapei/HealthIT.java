package ro.calitateaapei;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;

class HealthIT extends IntegrationTest {

  @LocalServerPort int port;

  @Test
  void healthIs200WhenTheDatabaseAnswers() {
    var response = new Api(port).get("/api/health");
    assertThat(response.statusCode()).isEqualTo(200);
    assertThat(response.body()).contains("\"status\":\"UP\"");
  }
}
