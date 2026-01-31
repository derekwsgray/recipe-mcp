package com.paprika.mcp.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** Wrapper for Paprika sync API responses. */
public record SyncApiResponse<T>(
    @JsonProperty("result") T result,
    @JsonProperty("error") SyncApiError error) {

  public static record SyncApiError(
      @JsonProperty("code") Integer code,
      @JsonProperty("message") String message) {}
}
