package io.testomat.junit.listeners;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.typesafe.config.Config;
import io.testomat.junit.dto.test_run.TestRunResponse;
import io.testomat.junit.helpers.AsyncHttpClient;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.engine.support.descriptor.MethodSource;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

@ExtendWith(MockitoExtension.class)
class JUnitTestsListenerTest {

  private static final ObjectMapper MAPPER = JsonMapper.builder().findAndAddModules().build();

  @Mock AsyncHttpClient client;

  @Mock Config config;

  JUnitTestsListener listener;

  @BeforeEach
  void setUp() {
    listener = spy(new JUnitTestsListener());

    listener.setClient(client);
    listener.setConfig(config);
  }

  @Test
  void testPlanExecutionStartedSetsSessionId() throws Exception {
    when(config.getString("testomat.testRunName")).thenReturn("My Test Run");
    when(config.getString("testomat.apiKey")).thenReturn("api-key");

    TestRunResponse apiResponse =
        new TestRunResponse("session-123", "url", "public-url", "running");

    when(client.post(eq("reporter"), anyMap(), anyString()))
        .thenReturn(CompletableFuture.completedFuture(MAPPER.writeValueAsString(apiResponse)));

    listener.testPlanExecutionStarted(mock(TestPlan.class));

    assertEquals("session-123", listener.getSessionId());
    verify(client).post(eq("reporter"), anyMap(), anyString());
  }

  @Test
  void testPlanExecutionFinishedCallsPutWithSessionId() throws Exception {
    when(config.getString("testomat.apiKey")).thenReturn("api-key");

    listener.setSessionId("session-123");

    when(client.put(anyString(), anyMap(), anyString()))
        .thenReturn(CompletableFuture.completedFuture(""));

    listener.testPlanExecutionFinished(mock(TestPlan.class));

    verify(client).put(eq("reporter/session-123"), anyMap(), anyString());
  }

  @Test
  void executionFinishedPassedTestSendsReport() throws Exception {
    when(config.getString("testomat.apiKey")).thenReturn("api-key");

    when(client.post(anyString(), anyMap(), anyString()))
        .thenReturn(CompletableFuture.completedFuture(""));

    Method method = SampleTest.class.getDeclaredMethod("successTest");

    TestIdentifier testIdentifier = mock(TestIdentifier.class);
    when(testIdentifier.isTest()).thenReturn(true);
    when(testIdentifier.getSource()).thenReturn(Optional.of(MethodSource.from(method)));

    listener.executionFinished(testIdentifier, TestExecutionResult.successful());

    verify(client)
        .post(
            contains("/testrun"),
            anyMap(),
            argThat(json -> json.contains("\"status\":\"passed\"")));
  }

  @Test
  void executionFinishedFailedTestSendsErrorAndStacktrace() throws Exception {
    when(config.getString("testomat.apiKey")).thenReturn("api-key");

    when(client.post(anyString(), anyMap(), anyString()))
        .thenReturn(CompletableFuture.completedFuture(""));

    Method method = SampleTest.class.getDeclaredMethod("failedTest");

    TestIdentifier testIdentifier = mock(TestIdentifier.class);
    when(testIdentifier.isTest()).thenReturn(true);
    when(testIdentifier.getSource()).thenReturn(Optional.of(MethodSource.from(method)));

    RuntimeException ex = new RuntimeException("boom");

    listener.executionFinished(testIdentifier, TestExecutionResult.failed(ex));

    verify(client)
        .post(
            contains("/testrun"),
            anyMap(),
            argThat(json -> json.contains("boom") && json.contains("RuntimeException")));
  }

  @Nested
  class SampleTest {

    @Test
    void successTest() {
      // used as method holder for listener tests
    }

    @Test
    void failedTest() {
      // used as method holder for listener tests
    }
  }
}
