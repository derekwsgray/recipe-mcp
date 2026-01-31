package com.paprika.mcp.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Category/tag from Paprika sync API. */
public record SyncCategory(
    @JsonProperty("uid") String uid,
    @JsonProperty("name") String name,
    @JsonProperty("order_flag") Integer orderFlag,
    @JsonProperty("parent_uid") String parentUid) {}
