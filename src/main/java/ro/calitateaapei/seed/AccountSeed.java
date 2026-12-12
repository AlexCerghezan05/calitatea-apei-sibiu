package ro.calitateaapei.seed;

import java.util.regex.Pattern;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ro.calitateaapei.user.Emails;
import ro.calitateaapei.user.Role;

/**
 * D-007: creates one ABONAT and one ADMIN test account when missing. In dev the passwords come in
 * plain and are hashed here; in prod only BCrypt hashes are accepted. An existing account is left
 * as it is. RequiredSettings has already checked that the variables are set.
 */
@Component
@Profile({"dev", "prod"})
public class AccountSeed implements ApplicationRunner {

  private static final Pattern BCRYPT = Pattern.compile("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");

  private final Environment environment;
  private final JdbcClient jdbc;
  private final PasswordEncoder passwordEncoder;

  public AccountSeed(Environment environment, JdbcClient jdbc, PasswordEncoder passwordEncoder) {
    this.environment = environment;
    this.jdbc = jdbc;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  @Transactional
  public void run(ApplicationArguments args) {
    String abonatHash = passwordHash("SEED_ABONAT");
    String adminHash = passwordHash("SEED_ADMIN");
    create(environment.getRequiredProperty("SEED_ABONAT_EMAIL"), abonatHash, Role.ABONAT);
    create(environment.getRequiredProperty("SEED_ADMIN_EMAIL"), adminHash, Role.ADMIN);
  }

  private String passwordHash(String prefix) {
    if (environment.matchesProfiles("prod")) {
      String name = prefix + "_PASSWORD_HASH";
      String hash = environment.getRequiredProperty(name);
      if (!BCRYPT.matcher(hash).matches()) {
        throw new IllegalStateException(name + " is not a BCrypt hash");
      }
      return hash;
    }
    return passwordEncoder.encode(environment.getRequiredProperty(prefix + "_PASSWORD"));
  }

  private void create(String email, String passwordHash, Role role) {
    jdbc.sql(
            "insert into users (email, password_hash, role) values (?, ?, ?)"
                + " on conflict (email) do nothing")
        .params(Emails.normalize(email), passwordHash, role.name())
        .update();
  }
}
