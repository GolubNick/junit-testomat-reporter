package io.testomat.junit.dto.test_run;

import com.fasterxml.jackson.annotation.JsonProperty;

public record FinishTestRunRequest(
    @JsonProperty("status_event") String statusEvent, double duration) {}
