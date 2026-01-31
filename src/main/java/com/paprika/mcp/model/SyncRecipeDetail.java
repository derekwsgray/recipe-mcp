package com.paprika.mcp.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** Full recipe from Paprika sync API. */
public record SyncRecipeDetail(
    @JsonProperty("uid") String uid,
    @JsonProperty("hash") String hash,
    @JsonProperty("name") String name,
    @JsonProperty("ingredients") String ingredients,
    @JsonProperty("directions") String directions,
    @JsonProperty("description") String description,
    @JsonProperty("notes") String notes,
    @JsonProperty("servings") String servings,
    @JsonProperty("prep_time") String prepTime,
    @JsonProperty("cook_time") String cookTime,
    @JsonProperty("total_time") String totalTime,
    @JsonProperty("source") String source,
    @JsonProperty("source_url") String sourceUrl,
    @JsonProperty("rating") Integer rating,
    @JsonProperty("difficulty") String difficulty,
    @JsonProperty("categories") List<String> categories,
    @JsonProperty("created") String created,
    @JsonProperty("on_favorites") Boolean onFavorites,
    @JsonProperty("in_trash") Boolean inTrash) {}
