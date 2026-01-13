package io.testomat.junit.listeners;

import static io.testomat.junit.helpers.JUnitTestsHelper.extractErrorMessage;
import static io.testomat.junit.helpers.JUnitTestsHelper.extractMethod;
import static io.testomat.junit.helpers.JUnitTestsHelper.extractStackTrace;

import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;
import io.testomat.junit.annotations.TestId;
import io.testomat.junit.annotations.Title;
import io.testomat.junit.configs.AsyncHttpClientSingleton;
import io.testomat.junit.dto.report_test.ReportTestRequest;
import io.testomat.junit.dto.report_test.TestRunStatus;
import io.testomat.junit.dto.test_run.CreateTestRunRequest;
import io.testomat.junit.dto.test_run.FinishTestRunRequest;
import io.testomat.junit.dto.test_run.TestRunResponse;
import io.testomat.junit.helpers.AsyncHttpClient;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Getter
@Setter
public class JUnitTestsListener implements TestExecutionListener {

  private static final ObjectMapper OBJECT_MAPPER =
      JsonMapper.builder().findAndAddModules().build();
  private AsyncHttpClient client = AsyncHttpClientSingleton.INSTANCE.getClient();
  Config config = ConfigFactory.load();

  @SuppressWarnings("PMD.AvoidUsingVolatile")
  private volatile String sessionId;

  private long startTime;
  private static final String REPORTER_PATH = "reporter";

  @Override
  @SneakyThrows
  public void testPlanExecutionStarted(TestPlan testPlan) {
    startTime = System.currentTimeMillis();
    CreateTestRunRequest request =
        new CreateTestRunRequest(config.getString("testomat.testRunName"));
    Map<String, String> queryParams = Map.of("api_key", config.getString("testomat.apiKey"));
    TestRunResponse response =
        client
            .post(REPORTER_PATH, queryParams, OBJECT_MAPPER.writeValueAsString(request))
            .thenApply(json -> OBJECT_MAPPER.readValue(json, TestRunResponse.class))
            .orTimeout(5, TimeUnit.SECONDS)
            .join();

    sessionId = response.uid();
    log.info("Test Plan Execution Started. Session ID: {}", sessionId);
  }

  @Override
  @SneakyThrows
  public void testPlanExecutionFinished(TestPlan testPlan) {
    long endTime = System.currentTimeMillis();
    double duration = (double) (endTime - startTime) / 1000;
    FinishTestRunRequest request = new FinishTestRunRequest("finish", duration);
    Map<String, String> queryParams = Map.of("api_key", config.getString("testomat.apiKey"));
    client
        .put(
            "%s/%s".formatted(REPORTER_PATH, sessionId),
            queryParams,
            OBJECT_MAPPER.writeValueAsString(request))
        .orTimeout(5, TimeUnit.SECONDS)
        .join();

    log.info("Test Plan Execution Finished. Session ID: {}", sessionId);
  }

  @Override
  public void executionFinished(
      TestIdentifier testIdentifier, TestExecutionResult testExecutionResult) {
    if (testIdentifier.isTest()) {
      extractMethod(testIdentifier)
          .ifPresent(
              method -> {
                String testId =
                    Optional.ofNullable(method.getAnnotation(TestId.class))
                        .map(TestId::value)
                        .orElse("");
                String title =
                    Optional.ofNullable(method.getAnnotation(Title.class))
                        .map(Title::value)
                        .orElse("");

                String className = method.getDeclaringClass().getSimpleName();
                String fileName = className + ".java";

                String errorMessage = "";
                String stackTrace = "";

                if (testExecutionResult.getStatus() == TestExecutionResult.Status.FAILED) {
                  errorMessage = extractErrorMessage(testExecutionResult);
                  stackTrace = extractStackTrace(testExecutionResult);
                }

                ReportTestRequest request =
                    new ReportTestRequest(
                        title,
                        testId,
                        className,
                        fileName,
                        TestRunStatus.getStatusFromJUnit(testExecutionResult.getStatus()),
                        errorMessage,
                        stackTrace);

                Map<String, String> queryParams =
                    Map.of("api_key", config.getString("testomat.apiKey"));

                client
                    .post(
                        "%s/%s/testrun".formatted(REPORTER_PATH, sessionId),
                        queryParams,
                        OBJECT_MAPPER.writeValueAsString(request))
                    .orTimeout(5, TimeUnit.SECONDS)
                    .exceptionally(ex -> {
                        log.warn("Failed to report test result (ignored)", ex);
                        return null;
                    });
              });
    }
  }
}
