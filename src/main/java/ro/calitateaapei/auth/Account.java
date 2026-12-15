package ro.calitateaapei.auth;

import org.springframework.security.core.Authentication;
import ro.calitateaapei.user.Role;

/** The signed-in account as the API shows it (C-002). The role comes from the server only. */
public record Account(String email, Role role) {

  public static Account from(Authentication authentication) {
    String role =
        authentication
            .getAuthorities()
            .iterator()
            .next()
            .getAuthority()
            .substring("ROLE_".length());
    return new Account(authentication.getName(), Role.valueOf(role));
  }
}
