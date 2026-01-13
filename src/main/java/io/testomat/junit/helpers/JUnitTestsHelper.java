package io.testomat.junit.helpers;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Method;
import java.util.Optional;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.engine.support.descriptor.MethodSource;
import org.junit.platform.launcher.TestIdentifier;

@Slf4j
@UtilityClass
public final class JUnitTestsHelper {

  public static Optional<Method> extractMethod(TestIdentifier testIdentifier) {

    if (!testIdentifier.isTest()) {
      return Optional.empty();
    }

    return testIdentifier
        .getSource()
        .filter(MethodSource.class::isInstance)
        .map(MethodSource.class::cast)
        .flatMap(
            ms -> {
              try {
                return Optional.of(ms.getJavaMethod());
              } catch (Exception e) {
                if (log.isErrorEnabled()) {
                  log.error(e.getMessage(), e);
                }
                return Optional.empty();
              }
            });
  }

  public static String extractErrorMessage(TestExecutionResult result) {
    return result
        .getThrowable()
        .map(t -> Optional.ofNullable(t.getMessage()).orElse(t.getClass().getSimpleName()))
        .orElse("");
  }

  public static String extractStackTrace(TestExecutionResult result) {
    return result
        .getThrowable()
        .map(
            t -> {
              StringWriter sw = new StringWriter();
              t.printStackTrace(new PrintWriter(sw));
              return sw.toString();
            })
        .orElse("");
  }
}
