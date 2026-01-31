package com.paprika.mcp.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Recipe reference from list endpoint (uid + hash only). */
public record SyncRecipeRef(
    @JsonProperty("uid") String uid,
    @JsonProperty("hash") String hash) {}
