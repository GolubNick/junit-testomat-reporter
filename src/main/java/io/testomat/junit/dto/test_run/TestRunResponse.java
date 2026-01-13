package io.testomat.junit.dto.test_run;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TestRunResponse(
    String uid, String url, @JsonProperty("public_url") String publicUrl, String status) {}
