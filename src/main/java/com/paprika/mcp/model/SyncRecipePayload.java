package com.paprika.mcp.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Paprika sync API recipe format. Uses newline-separated strings for ingredients
 * and directions. Per https://gist.github.com/mattdsteele/7386ec363badfdeaad05a418b9a1f30a
 */
public record SyncRecipePayload(
    @JsonProperty("uid") String uid,
    @JsonProperty("hash") String hash,
    @JsonProperty("name") String name,
    @JsonProperty("ingredients") String ingredients,
    @JsonProperty("directions") String directions,
    @JsonProperty("description") String description,
    @JsonProperty("servings") String servings,
    @JsonProperty("prep_time") String prepTime,
    @JsonProperty("cook_time") String cookTime,
    @JsonProperty("source") String source,
    @JsonProperty("source_url") String sourceUrl,
    @JsonProperty("notes") String notes,
    @JsonProperty("rating") int rating,
    @JsonProperty("difficulty") String difficulty,
    @JsonProperty("created") String created,
    @JsonProperty("image_url") String imageUrl,
    @JsonProperty("on_favorites") int onFavorites,
    @JsonProperty("photo_hash") String photoHash,
    @JsonProperty("photo") String photo,
    @JsonProperty("nutritional_info") String nutritionalInfo,
    @JsonProperty("scale") Object scale,
    @JsonProperty("deleted") boolean deleted,
    @JsonProperty("categories") List<String> categories) {}
