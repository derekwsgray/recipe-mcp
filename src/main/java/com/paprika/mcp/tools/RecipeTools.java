package com.paprika.mcp.tools;

import com.paprika.mcp.client.PaprikaAuthException;
import com.paprika.mcp.client.PaprikaClient;
import com.paprika.mcp.mapper.RecipeMapper;
import com.paprika.mcp.model.PaprikaRecipe;
import com.paprika.mcp.model.RecipeInput;
import com.paprika.mcp.service.RecipeParseService;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * MCP tools for Paprika recipe management.
 * add_recipe: Add a structured recipe to Paprika.
 * parse_and_add_recipe: Parse raw text or URL content, structure with AI, then add to Paprika.
 */
@Component
public class RecipeTools {

  private static final Logger log = LoggerFactory.getLogger(RecipeTools.class);

  private final PaprikaClient paprikaClient;
  private final RecipeMapper recipeMapper;
  private final Optional<RecipeParseService> recipeParseService;
  private final RestClient restClient;

  public RecipeTools(
      PaprikaClient paprikaClient,
      RecipeMapper recipeMapper,
      @Autowired(required = false) RecipeParseService recipeParseService,
      RestClient.Builder restClientBuilder) {
    this.paprikaClient = paprikaClient;
    this.recipeMapper = recipeMapper;
    this.recipeParseService = Optional.ofNullable(recipeParseService);
    this.restClient = restClientBuilder.build();
  }

  @Tool(
      name = "add_recipe",
      description =
          "Add a recipe to the user's Paprika account. Accepts a JSON object with: name (required),"
              + " ingredients (array of strings), directions (array of strings), description,"
              + " servings, prep_time, cook_time, source, source_url.")
  public String addRecipe(
      @ToolParam(description = "Recipe name", required = true) String name,
      @ToolParam(description = "List of ingredients", required = false) List<String> ingredients,
      @ToolParam(description = "List of cooking directions/steps", required = false) List<String> directions,
      @ToolParam(description = "Recipe description", required = false) String description,
      @ToolParam(description = "Number of servings", required = false) String servings,
      @ToolParam(description = "Prep time e.g. 15 min", required = false) String prepTime,
      @ToolParam(description = "Cook time e.g. 30 min", required = false) String cookTime,
      @ToolParam(description = "Source name", required = false) String source,
      @ToolParam(description = "Source URL", required = false) String sourceUrl) {
    try {
      RecipeInput input =
          RecipeInput.builder()
              .name(name)
              .ingredients(ingredients != null ? ingredients : List.of())
              .directions(directions != null ? directions : List.of())
              .description(description)
              .servings(servings)
              .prepTime(prepTime)
              .cookTime(cookTime)
              .source(source)
              .sourceUrl(sourceUrl)
              .build();

      PaprikaRecipe paprikaRecipe = recipeMapper.toPaprikaRecipe(input);
      String hash = paprikaClient.addRecipe(paprikaRecipe);
      return "Recipe '%s' added successfully to Paprika (hash: %s).".formatted(name, hash);
    } catch (PaprikaAuthException e) {
      log.warn("Paprika auth failed: {}", e.getMessage());
      return "Error: " + e.getMessage();
    } catch (Exception e) {
      log.error("Failed to add recipe", e);
      return "Error adding recipe: " + e.getMessage();
    }
  }

  @Tool(
      name = "parse_and_add_recipe",
      description =
          "Parse raw recipe text or fetch content from a URL, extract structured recipe data using"
              + " AI, then add it to the user's Paprika account. Use this when the user provides"
              + " recipe content from a webpage, copy-paste, or conversation.")
  public String parseAndAddRecipe(
      @ToolParam(
              description =
                  "Raw recipe text or a URL to fetch recipe content from",
              required = true)
          String textOrUrl) {
    try {
      if (recipeParseService.isEmpty()) {
        return "Error: OpenAI API key (OPENAI_API_KEY) is not configured. "
            + "Set it in .env to use AI-powered recipe parsing.";
      }

      String rawText = fetchTextIfUrl(textOrUrl);

      RecipeInput parsed = recipeParseService.get().parseRecipe(rawText);
      if (parsed == null) {
        return "Error: Could not parse recipe from the provided text.";
      }

      PaprikaRecipe paprikaRecipe = recipeMapper.toPaprikaRecipe(parsed);
      String hash = paprikaClient.addRecipe(paprikaRecipe);
      return "Recipe '%s' parsed and added successfully to Paprika (hash: %s)."
          .formatted(parsed.name(), hash);
    } catch (PaprikaAuthException e) {
      log.warn("Paprika auth failed: {}", e.getMessage());
      return "Error: " + e.getMessage();
    } catch (Exception e) {
      log.error("Failed to parse and add recipe", e);
      return "Error: " + e.getMessage();
    }
  }

  private String fetchTextIfUrl(String textOrUrl) {
    if (textOrUrl == null || textOrUrl.isBlank()) {
      return textOrUrl;
    }
    String trimmed = textOrUrl.trim();
    if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
      return restClient.get().uri(trimmed).retrieve().body(String.class);
    }
    return trimmed;
  }
}
