package ro.calitateaapei;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;

class MigrationIT extends IntegrationTest {

  @Autowired JdbcClient jdbc;

  @Test
  void usersTableAcceptsBothRoles() {
    insert(email(), "ABONAT");
    insert(email(), "ADMIN");
  }

  @Test
  void usersTableRejectsAnyOtherRole() {
    assertThatThrownBy(() -> insert(email(), "VIZITATOR"))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  void emailIsUnique() {
    String email = email();
    insert(email, "ABONAT");
    assertThatThrownBy(() -> insert(email, "ADMIN"))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  void createdAtIsSetByTheDatabase() {
    String email = email();
    insert(email, "ABONAT");
    assertThat(
            jdbc.sql("select created_at is not null from users where email = ?")
                .param(email)
                .query(Boolean.class)
                .single())
        .isTrue();
  }

  private void insert(String email, String role) {
    jdbc.sql("insert into users (email, password_hash, role) values (?, ?, ?)")
        .params(email, "$2a$10$notarealhashnotarealhashnotarealhashnotarealhash12", role)
        .update();
  }

  private static String email() {
    return UUID.randomUUID() + "@test.local";
  }
}
