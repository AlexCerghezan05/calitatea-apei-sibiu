package ro.calitateaapei;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A browser-like HTTP client for integration tests: real HTTP against the running app, keeps
 * cookies by name and sends the CSRF header the way the frontend does.
 */
public final class Api {

  private final HttpClient http = HttpClient.newHttpClient();
  private final String base;
  private final Map<String, String> cookies = new LinkedHashMap<>();

  public Api(int port) {
    this.base = "http://localhost:" + port;
  }

  public HttpResponse<String> get(String path) {
    return send(HttpRequest.newBuilder(URI.create(base + path)).GET());
  }

  public HttpResponse<String> postJson(String path, String json) {
    return postJson(path, json, true);
  }

  public HttpResponse<String> postJson(String path, String json, boolean withCsrf) {
    HttpRequest.Builder request =
        HttpRequest.newBuilder(URI.create(base + path))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json));
    if (withCsrf) {
      if (!cookies.containsKey("XSRF-TOKEN")) {
        get("/api/auth/csrf");
      }
      if (!cookies.containsKey("XSRF-TOKEN")) {
        throw new IllegalStateException("No XSRF-TOKEN cookie after GET /api/auth/csrf");
      }
      request.header("X-XSRF-TOKEN", cookies.get("XSRF-TOKEN"));
    }
    return send(request);
  }

  public String cookie(String name) {
    return cookies.get(name);
  }

  /** All Set-Cookie headers of a response for the named cookie. */
  public static List<String> setCookies(HttpResponse<?> response, String name) {
    return response.headers().allValues("Set-Cookie").stream()
        .filter(c -> c.startsWith(name + "="))
        .toList();
  }

  private HttpResponse<String> send(HttpRequest.Builder request) {
    if (!cookies.isEmpty()) {
      request.header(
          "Cookie",
          String.join(
              "; ",
              cookies.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue()).toList()));
    }
    try {
      HttpResponse<String> response =
          http.send(request.build(), HttpResponse.BodyHandlers.ofString());
      for (String setCookie : response.headers().allValues("Set-Cookie")) {
        String pair = setCookie.split(";", 2)[0];
        String name = pair.substring(0, pair.indexOf('='));
        String value = pair.substring(pair.indexOf('=') + 1);
        if (value.isEmpty() || setCookie.contains("Max-Age=0")) {
          cookies.remove(name);
        } else {
          cookies.put(name, value);
        }
      }
      return response;
    } catch (IOException e) {
      throw new IllegalStateException(e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException(e);
    }
  }
}
