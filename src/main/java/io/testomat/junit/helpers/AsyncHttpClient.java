package io.testomat.junit.helpers;

import static java.net.http.HttpRequest.BodyPublishers;
import static java.net.http.HttpResponse.BodyHandlers;
import static org.apache.hc.core5.http.Method.POST;
import static org.apache.hc.core5.http.Method.PUT;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import org.apache.hc.core5.http.Method;
import org.apache.hc.core5.net.URIBuilder;

public class AsyncHttpClient {

  private final HttpClient httpClient;

  public AsyncHttpClient() {
    this.httpClient =
        HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(10))
            .build();
  }

  public CompletableFuture<String> post(String path, Map<String, String> queryParams, String body) {
    return send(POST, path, queryParams, body);
  }

  public CompletableFuture<String> put(String path, Map<String, String> queryParams, String body) {
    return send(PUT, path, queryParams, body);
  }

  private CompletableFuture<String> send(
      Method method, String path, Map<String, String> queryParams, String body) {
    URI uri = buildUri(path, queryParams);

    HttpRequest.Builder builder =
        HttpRequest.newBuilder()
            .uri(uri)
            .header("Content-Type", "application/json")
            .timeout(Duration.ofSeconds(30));

    switch (method) {
      case POST -> builder.POST(BodyPublishers.ofString(body));
      case PUT -> builder.PUT(BodyPublishers.ofString(body));
      default -> throw new IllegalArgumentException("Unsupported method: " + method);
    }

    return httpClient
        .sendAsync(builder.build(), BodyHandlers.ofString())
        .thenApply(this::handleResponse);
  }

  private String handleResponse(HttpResponse<String> response) {
    if (response.statusCode() >= 200 && response.statusCode() < 300) {
      return response.body();
    }
    throw new RuntimeException("HTTP error: " + response.statusCode() + " body=" + response.body());
  }

  private URI buildUri(String path, Map<String, String> queryParams) {
    try {
      URIBuilder builder = new URIBuilder("https://app.testomat.io/api/%s".formatted(path));
      queryParams.forEach(builder::addParameter);
      return builder.build();
    } catch (URISyntaxException e) {
      throw new RuntimeException(e);
    }
  }
}
