package ro.calitateaapei;

import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** Creates accounts straight in the database, with a BCrypt hash and a unique email. */
public final class TestUsers {

  public record TestUser(String email, String password, String role) {}

  private static final BCryptPasswordEncoder BCRYPT = new BCryptPasswordEncoder();

  private TestUsers() {}

  public static TestUser create(JdbcClient jdbc, String role) {
    String email = role.toLowerCase() + "-" + UUID.randomUUID() + "@test.local";
    String password = "parola-" + UUID.randomUUID();
    jdbc.sql("insert into users (email, password_hash, role) values (?, ?, ?)")
        .params(email, BCRYPT.encode(password), role)
        .update();
    return new TestUser(email, password, role);
  }

  public static String loginJson(String email, String password) {
    return "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
  }
}
