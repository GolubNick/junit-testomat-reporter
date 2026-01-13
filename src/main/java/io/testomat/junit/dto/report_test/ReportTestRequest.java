package io.testomat.junit.dto.report_test;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ReportTestRequest(
    String title,
    @JsonProperty("test_id") String testId,
    @JsonProperty("suite_title") String suiteTitle,
    String file,
    TestRunStatus status,
    String message,
    String stack) {}
