package ro.calitateaapei.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.CompositeLogoutHandler;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.authentication.session.CompositeSessionAuthenticationStrategy;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfAuthenticationStrategy;
import org.springframework.security.web.csrf.CsrfLogoutHandler;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ro.calitateaapei.user.Emails;

/** Login, logout and the CSRF cookie (D-005, C-002). */
@RestController
public class AuthController {

  public record LoginRequest(@NotBlank String email, @NotBlank String password) {}

  public record TooManyAttempts(String error, int retryAfterSeconds) {}

  private final AuthenticationManager authenticationManager;
  private final LoginRateLimiter rateLimiter;
  private final SessionAuthenticationStrategy sessionStrategy;
  private final LogoutHandler logoutHandler;
  private final SecurityContextRepository contextRepository =
      new HttpSessionSecurityContextRepository();

  public AuthController(
      AuthenticationManager authenticationManager,
      LoginRateLimiter rateLimiter,
      CookieCsrfTokenRepository csrfTokens) {
    this.authenticationManager = authenticationManager;
    this.rateLimiter = rateLimiter;
    this.sessionStrategy =
        new CompositeSessionAuthenticationStrategy(
            List.of(
                new ChangeSessionIdAuthenticationStrategy(),
                new CsrfAuthenticationStrategy(csrfTokens)));
    this.logoutHandler =
        new CompositeLogoutHandler(
            new CsrfLogoutHandler(csrfTokens), new SecurityContextLogoutHandler());
  }

  /** Sets the XSRF-TOKEN cookie the frontend sends back as X-XSRF-TOKEN. */
  @GetMapping("/api/auth/csrf")
  public ResponseEntity<Void> csrf(CsrfToken token) {
    token.getToken();
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/api/auth/login")
  public ResponseEntity<?> login(
      @Valid @RequestBody LoginRequest body,
      HttpServletRequest request,
      HttpServletResponse response) {
    String email = Emails.normalize(body.email());
    Optional<Integer> retryAfter = rateLimiter.retryAfterSeconds(email);
    if (retryAfter.isPresent()) {
      return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
          .header(HttpHeaders.RETRY_AFTER, retryAfter.get().toString())
          .body(new TooManyAttempts("too_many_attempts", retryAfter.get()));
    }
    Authentication authentication;
    try {
      authentication =
          authenticationManager.authenticate(
              UsernamePasswordAuthenticationToken.unauthenticated(email, body.password()));
    } catch (AuthenticationException e) {
      rateLimiter.record(email, request.getRemoteAddr(), false);
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(Map.of("error", "invalid_credentials"));
    }
    rateLimiter.record(email, request.getRemoteAddr(), true);
    sessionStrategy.onAuthentication(authentication, request, response);
    SecurityContext context = SecurityContextHolder.createEmptyContext();
    context.setAuthentication(authentication);
    SecurityContextHolder.setContext(context);
    contextRepository.saveContext(context, request, response);
    return ResponseEntity.ok(Account.from(authentication));
  }

  @PostMapping("/api/auth/logout")
  public ResponseEntity<Void> logout(
      HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
    logoutHandler.logout(request, response, authentication);
    return ResponseEntity.noContent().build();
  }
}
