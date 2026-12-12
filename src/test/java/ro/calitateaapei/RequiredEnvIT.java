package ro.calitateaapei;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;

/** D-007: no fallback values; a missing setting or profile stops the start, naming it. */
class RequiredEnvIT {

  private static final String BCRYPT =
      "$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5BWX4Z1XOy6TE6d2fWs2hnGqhpQmK";

  @Test
  void missingDatabasePasswordStopsTheStart() {
    Map<String, Object> settings = database();
    settings.remove("DB_PASSWORD");
    assertStartFails(settings, "test", "Missing required environment variable DB_PASSWORD");
  }

  @Test
  void emptyDatabasePasswordStopsTheStart() {
    Map<String, Object> settings = database();
    settings.put("DB_PASSWORD", "");
    assertStartFails(settings, "test", "Missing required environment variable DB_PASSWORD");
  }

  @Test
  void noActiveProfileStopsTheStart() {
    assertStartFails(database(), null, "Exactly one active profile is required: dev, prod, test");
  }

  @Test
  void twoProfilesStopTheStart() {
    assertStartFails(
        database(), "dev,prod", "Exactly one active profile is required: dev, prod, test");
  }

  @Test
  void devWithoutASeedPasswordStopsTheStart() {
    Map<String, Object> settings = database();
    settings.put("SEED_ABONAT_EMAIL", "abonat@test.local");
    settings.put("SEED_ADMIN_EMAIL", "admin@test.local");
    settings.put("SEED_ADMIN_PASSWORD", "parola-admin");
    assertStartFails(
        settings, "dev", "Missing required environment variable SEED_ABONAT_PASSWORD");
  }

  @Test
  void prodWithoutASeedHashStopsTheStart() {
    Map<String, Object> settings = database();
    settings.put("SEED_ABONAT_EMAIL", "abonat@test.local");
    settings.put("SEED_ABONAT_PASSWORD_HASH", BCRYPT);
    settings.put("SEED_ADMIN_EMAIL", "admin@test.local");
    assertStartFails(
        settings, "prod", "Missing required environment variable SEED_ADMIN_PASSWORD_HASH");
  }

  @Test
  void prodDoesNotAcceptPlainPasswordsInsteadOfHashes() {
    Map<String, Object> settings = database();
    settings.put("SEED_ABONAT_EMAIL", "abonat@test.local");
    settings.put("SEED_ABONAT_PASSWORD", "parola-abonat");
    settings.put("SEED_ADMIN_EMAIL", "admin@test.local");
    settings.put("SEED_ADMIN_PASSWORD", "parola-admin");
    assertStartFails(
        settings, "prod", "Missing required environment variable SEED_ABONAT_PASSWORD_HASH");
  }

  private static Map<String, Object> database() {
    Map<String, Object> settings = new HashMap<>();
    settings.put("server.port", "0");
    settings.put("DB_URL", IntegrationTest.POSTGRES.getJdbcUrl());
    settings.put("DB_USER", IntegrationTest.POSTGRES.getUsername());
    settings.put("DB_PASSWORD", IntegrationTest.POSTGRES.getPassword());
    return settings;
  }

  private static void assertStartFails(Map<String, Object> settings, String profiles, String why) {
    SpringApplicationBuilder app =
        new SpringApplicationBuilder(Application.class)
            .web(WebApplicationType.SERVLET)
            .properties(settings);
    if (profiles != null) {
      app.profiles(profiles.split(","));
    }
    assertThatThrownBy(() -> app.run().close()).hasStackTraceContaining(why);
  }
}
