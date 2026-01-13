package io.testomat.junit.dto.report_test;

import java.util.Locale;
import org.junit.platform.engine.TestExecutionResult.Status;

public enum TestRunStatus {
  passed,
  failed,
  skipped;

  public static TestRunStatus getStatusFromJUnit(Status junitStatus) {
    String status = junitStatus.name();
    return switch (status.toUpperCase(Locale.ROOT)) {
      case "SUCCESSFUL" -> passed;
      case "ABORTED" -> skipped;
      case "FAILED" -> failed;
      default ->
          throw new IllegalStateException("Unexpected value: " + status.toUpperCase(Locale.ROOT));
    };
  }
}
