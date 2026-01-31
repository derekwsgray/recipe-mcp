package com.paprika.mcp.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Paprika API recipe payload structure.
 * Based on community reverse-engineering of the Paprika app API.
 */
public record PaprikaRecipe(
    @JsonProperty("hash") String hash,
    @JsonProperty("uid") String uid,
    @JsonProperty("name") String name,
    @JsonProperty("ingredients") List<String> ingredients,
    @JsonProperty("directions") List<String> directions,
    @JsonProperty("description") String description,
    @JsonProperty("servings") String servings,
    @JsonProperty("prep_time") String prepTime,
    @JsonProperty("cook_time") String cookTime,
    @JsonProperty("source") String source,
    @JsonProperty("source_url") String sourceUrl) {

  public static PaprikaRecipeBuilder builder() {
    return new PaprikaRecipeBuilder();
  }

  public static class PaprikaRecipeBuilder {
    private String hash;
    private String uid;
    private String name;
    private List<String> ingredients;
    private List<String> directions;
    private String description;
    private String servings;
    private String prepTime;
    private String cookTime;
    private String source;
    private String sourceUrl;

    public PaprikaRecipeBuilder hash(String hash) {
      this.hash = hash;
      return this;
    }

    public PaprikaRecipeBuilder uid(String uid) {
      this.uid = uid;
      return this;
    }

    public PaprikaRecipeBuilder name(String name) {
      this.name = name;
      return this;
    }

    public PaprikaRecipeBuilder ingredients(List<String> ingredients) {
      this.ingredients = ingredients;
      return this;
    }

    public PaprikaRecipeBuilder directions(List<String> directions) {
      this.directions = directions;
      return this;
    }

    public PaprikaRecipeBuilder description(String description) {
      this.description = description;
      return this;
    }

    public PaprikaRecipeBuilder servings(String servings) {
      this.servings = servings;
      return this;
    }

    public PaprikaRecipeBuilder prepTime(String prepTime) {
      this.prepTime = prepTime;
      return this;
    }

    public PaprikaRecipeBuilder cookTime(String cookTime) {
      this.cookTime = cookTime;
      return this;
    }

    public PaprikaRecipeBuilder source(String source) {
      this.source = source;
      return this;
    }

    public PaprikaRecipeBuilder sourceUrl(String sourceUrl) {
      this.sourceUrl = sourceUrl;
      return this;
    }

    public PaprikaRecipe build() {
      return new PaprikaRecipe(
          hash,
          uid,
          name,
          ingredients != null ? ingredients : List.of(),
          directions != null ? directions : List.of(),
          description != null ? description : "",
          servings != null ? servings : "",
          prepTime != null ? prepTime : "",
          cookTime != null ? cookTime : "",
          source != null ? source : "",
          sourceUrl != null ? sourceUrl : "");
    }
  }
}
