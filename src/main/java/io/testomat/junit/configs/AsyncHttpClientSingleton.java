package io.testomat.junit.configs;

import io.testomat.junit.helpers.AsyncHttpClient;
import lombok.Getter;

@Getter
public enum AsyncHttpClientSingleton {
  INSTANCE;

  private final AsyncHttpClient client;

  AsyncHttpClientSingleton() {
    this.client = new AsyncHttpClient();
  }
}
