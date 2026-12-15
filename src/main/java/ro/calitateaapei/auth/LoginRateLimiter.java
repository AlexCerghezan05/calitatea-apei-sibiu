package ro.calitateaapei.auth;

import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * D-006: 5 failed logins for one normalized email within 15 minutes block that email until the
 * oldest counted failure leaves the window. A successful login resets the count: only failures
 * after the email's last success are counted. State lives in PostgreSQL and time is the database's.
 */
@Component
public class LoginRateLimiter {

  private final JdbcClient jdbc;

  public LoginRateLimiter(JdbcClient jdbc) {
    this.jdbc = jdbc;
  }

  /** Seconds until the email may try again, or empty when it is not blocked. */
  public Optional<Integer> retryAfterSeconds(String email) {
    return jdbc.sql(
            """
            select greatest(1, ceil(extract(epoch from
                     min(attempted_at) + interval '15 minutes' - now())))::int
            from (select attempted_at from login_attempts
                  where email = ? and not succeeded
                    and attempted_at > now() - interval '15 minutes'
                    and id > coalesce((select max(id) from login_attempts
                                       where email = ? and succeeded), 0)
                  order by attempted_at desc
                  limit 5) recent
            having count(*) >= 5
            """)
        .params(email, email)
        .query(Integer.class)
        .optional();
  }

  public void record(String email, String ip, boolean succeeded) {
    jdbc.sql("insert into login_attempts (email, ip, succeeded) values (?, ?, ?)")
        .params(email, ip, succeeded)
        .update();
  }
}
