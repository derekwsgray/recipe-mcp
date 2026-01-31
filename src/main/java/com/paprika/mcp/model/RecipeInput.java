package com.paprika.mcp.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Input model for add_recipe tool - accepts recipe data from LLM.
 */
public record RecipeInput(
    @JsonProperty("name") String name,
    @JsonProperty("ingredients") List<String> ingredients,
    @JsonProperty("directions") List<String> directions,
    @JsonProperty("description") String description,
    @JsonProperty("servings") String servings,
    @JsonProperty("prep_time") String prepTime,
    @JsonProperty("cook_time") String cookTime,
    @JsonProperty("source") String source,
    @JsonProperty("source_url") String sourceUrl) {

  public static RecipeInputBuilder builder() {
    return new RecipeInputBuilder();
  }

  public static class RecipeInputBuilder {
    private String name;
    private List<String> ingredients;
    private List<String> directions;
    private String description;
    private String servings;
    private String prepTime;
    private String cookTime;
    private String source;
    private String sourceUrl;

    public RecipeInputBuilder name(String name) {
      this.name = name;
      return this;
    }

    public RecipeInputBuilder ingredients(List<String> ingredients) {
      this.ingredients = ingredients;
      return this;
    }

    public RecipeInputBuilder directions(List<String> directions) {
      this.directions = directions;
      return this;
    }

    public RecipeInputBuilder description(String description) {
      this.description = description;
      return this;
    }

    public RecipeInputBuilder servings(String servings) {
      this.servings = servings;
      return this;
    }

    public RecipeInputBuilder prepTime(String prepTime) {
      this.prepTime = prepTime;
      return this;
    }

    public RecipeInputBuilder cookTime(String cookTime) {
      this.cookTime = cookTime;
      return this;
    }

    public RecipeInputBuilder source(String source) {
      this.source = source;
      return this;
    }

    public RecipeInputBuilder sourceUrl(String sourceUrl) {
      this.sourceUrl = sourceUrl;
      return this;
    }

    public RecipeInput build() {
      return new RecipeInput(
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
