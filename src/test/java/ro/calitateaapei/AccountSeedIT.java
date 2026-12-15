package ro.calitateaapei;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** D-007: one ABONAT and one ADMIN test account, from variables, created when missing. */
class AccountSeedIT {

  private static final BCryptPasswordEncoder BCRYPT = new BCryptPasswordEncoder();

  private final JdbcClient jdbc =
      JdbcClient.create(
          new DriverManagerDataSource(
              IntegrationTest.POSTGRES.getJdbcUrl(),
              IntegrationTest.POSTGRES.getUsername(),
              IntegrationTest.POSTGRES.getPassword()));

  private final String abonat = "abonat-" + UUID.randomUUID() + "@test.local";
  private final String admin = "admin-" + UUID.randomUUID() + "@test.local";

  @Test
  void devCreatesBothAccountsWithBcryptHashesOfThePasswords() {
    start("dev", dev());

    assertThat(role(abonat)).isEqualTo("ABONAT");
    assertThat(role(admin)).isEqualTo("ADMIN");
    assertThat(hash(abonat)).startsWith("$2").isNotEqualTo("parola-abonat");
    assertThat(BCRYPT.matches("parola-abonat", hash(abonat))).isTrue();
    assertThat(BCRYPT.matches("parola-admin", hash(admin))).isTrue();
  }

  @Test
  void devSeedIsIdempotent() {
    start("dev", dev());
    String first = hash(abonat);

    start("dev", dev());

    assertThat(count(abonat)).isEqualTo(1);
    assertThat(count(admin)).isEqualTo(1);
    assertThat(hash(abonat)).isEqualTo(first);
  }

  @Test
  void devNormalizesTheSeedEmails() {
    Map<String, Object> settings = dev();
    settings.put("SEED_ABONAT_EMAIL", " " + abonat.toUpperCase() + " ");
    start("dev", settings);
    assertThat(count(abonat)).isEqualTo(1);
  }

  @Test
  void prodStoresTheGivenHashesAsTheyAre() {
    String abonatHash = BCRYPT.encode("parola-abonat");
    String adminHash = BCRYPT.encode("parola-admin");

    start("prod", prod(abonatHash, adminHash));

    assertThat(hash(abonat)).isEqualTo(abonatHash);
    assertThat(hash(admin)).isEqualTo(adminHash);
    assertThat(role(admin)).isEqualTo("ADMIN");
  }

  @Test
  void prodRefusesAValueThatIsNotABcryptHash() {
    Map<String, Object> settings = prod(BCRYPT.encode("parola-abonat"), "parola-admin");
    assertThatThrownBy(() -> start("prod", settings))
        .hasStackTraceContaining("SEED_ADMIN_PASSWORD_HASH is not a BCrypt hash");
    assertThat(count(admin)).isZero();
  }

  @Test
  void anExistingAccountIsNotChanged() {
    String existing = BCRYPT.encode("alta-parola");
    jdbc.sql("insert into users (email, password_hash, role) values (?, ?, 'ABONAT')")
        .params(admin, existing)
        .update();

    start("dev", dev());

    assertThat(hash(admin)).isEqualTo(existing);
    assertThat(role(admin)).isEqualTo("ABONAT");
  }

  private Map<String, Object> dev() {
    Map<String, Object> settings = database();
    settings.put("SEED_ABONAT_EMAIL", abonat);
    settings.put("SEED_ABONAT_PASSWORD", "parola-abonat");
    settings.put("SEED_ADMIN_EMAIL", admin);
    settings.put("SEED_ADMIN_PASSWORD", "parola-admin");
    return settings;
  }

  private Map<String, Object> prod(String abonatHash, String adminHash) {
    Map<String, Object> settings = database();
    settings.put("SEED_ABONAT_EMAIL", abonat);
    settings.put("SEED_ABONAT_PASSWORD_HASH", abonatHash);
    settings.put("SEED_ADMIN_EMAIL", admin);
    settings.put("SEED_ADMIN_PASSWORD_HASH", adminHash);
    return settings;
  }

  private static Map<String, Object> database() {
    Map<String, Object> settings = new HashMap<>();
    settings.put("server.port", "0");
    settings.put("DB_URL", IntegrationTest.POSTGRES.getJdbcUrl());
    settings.put("DB_USER", IntegrationTest.POSTGRES.getUsername());
    settings.put("DB_PASSWORD", IntegrationTest.POSTGRES.getPassword());
    return settings;
  }

  private static void start(String profile, Map<String, Object> settings) {
    new SpringApplicationBuilder(Application.class)
        .profiles(profile)
        .properties(settings)
        .run()
        .close();
  }

  private String role(String email) {
    return jdbc.sql("select role from users where email = ?")
        .param(email)
        .query(String.class)
        .single();
  }

  private String hash(String email) {
    return jdbc.sql("select password_hash from users where email = ?")
        .param(email)
        .query(String.class)
        .single();
  }

  private int count(String email) {
    return jdbc.sql("select count(*) from users where email = ?")
        .param(email)
        .query(Integer.class)
        .single();
  }
}
