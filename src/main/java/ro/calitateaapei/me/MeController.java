package ro.calitateaapei.me;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import ro.calitateaapei.auth.Account;

@RestController
public class MeController {

  /** The signed-in account; 401 without login (SecurityConfig). */
  @GetMapping("/api/me")
  public Account me(Authentication authentication) {
    return Account.from(authentication);
  }
}
