package ro.calitateaapei.user;

import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {

  public record UserRow(String email, String passwordHash, Role role) {}

  private final JdbcClient jdbc;

  public UserRepository(JdbcClient jdbc) {
    this.jdbc = jdbc;
  }

  public Optional<UserRow> findByEmail(String normalizedEmail) {
    return jdbc.sql("select email, password_hash, role from users where email = ?")
        .param(normalizedEmail)
        .query((rs, n) ->
            new UserRow(
                rs.getString("email"),
                rs.getString("password_hash"),
                Role.valueOf(rs.getString("role"))))
        .optional();
  }
}
