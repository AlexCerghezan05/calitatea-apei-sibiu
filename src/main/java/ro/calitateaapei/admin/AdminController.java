package ro.calitateaapei.admin;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminController {

  /** ADMIN only (SecurityConfig): 403 for ABONAT, 401 without login. */
  @GetMapping("/api/admin/ping")
  public Map<String, String> ping() {
    return Map.of("status", "ok");
  }
}
