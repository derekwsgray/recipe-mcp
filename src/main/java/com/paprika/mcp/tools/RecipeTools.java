package com.paprika.mcp.tools;

import com.paprika.mcp.client.PaprikaAuthException;
import com.paprika.mcp.client.PaprikaClient;
import com.paprika.mcp.mapper.RecipeMapper;
import com.paprika.mcp.model.PaprikaRecipe;
import com.paprika.mcp.model.RecipeInput;
import com.paprika.mcp.model.SyncCategory;
import com.paprika.mcp.model.SyncRecipeDetail;
import com.paprika.mcp.model.SyncRecipeRef;
import com.paprika.mcp.service.RecipeParseService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * MCP tools for Paprika recipe management.
 * add_recipe, parse_and_add_recipe: Add recipes.
 * list_categories, get_recipe, list_recipes, search_recipes: Browse and search recipes.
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

  @Tool(
      name = "list_categories",
      description =
          "List all recipe categories/tags in the user's Paprika account (e.g. Dinner, Chicken,"
              + " Desserts). Use this to see available tags for searching.")
  public String listCategories() {
    try {
      List<SyncCategory> categories = paprikaClient.getCategories();
      if (categories.isEmpty()) {
        return "No categories found in Paprika.";
      }
      return categories.stream()
          .map(c -> "• " + c.name() + " (uid: " + c.uid() + ")")
          .collect(Collectors.joining("\n"));
    } catch (PaprikaAuthException e) {
      log.warn("Paprika auth failed: {}", e.getMessage());
      return "Error: " + e.getMessage();
    } catch (Exception e) {
      log.error("Failed to list categories", e);
      return "Error: " + e.getMessage();
    }
  }

  @Tool(
      name = "get_recipe",
      description =
          "Fetch a full recipe by its UID. Use list_recipes or search_recipes first to find the"
              + " UID.")
  public String getRecipe(
      @ToolParam(description = "Recipe UID (e.g. from list_recipes)", required = true) String uid) {
    try {
      SyncRecipeDetail recipe = paprikaClient.getRecipe(uid);
      if (recipe == null) {
        return "Recipe not found.";
      }
      return formatRecipe(recipe);
    } catch (PaprikaAuthException e) {
      log.warn("Paprika auth failed: {}", e.getMessage());
      return "Error: " + e.getMessage();
    } catch (Exception e) {
      log.error("Failed to get recipe", e);
      return "Error: " + e.getMessage();
    }
  }

  @Tool(
      name = "list_recipes",
      description =
          "List all recipes in the user's Paprika account. Returns recipe names and UIDs. Use"
              + " get_recipe(uid) to fetch full details for a specific recipe.")
  public String listRecipes() {
    try {
      List<SyncRecipeRef> refs = paprikaClient.getRecipes();
      if (refs.isEmpty()) {
        return "No recipes found in Paprika.";
      }
      List<SyncRecipeDetail> details = new ArrayList<>();
      int limit = Math.min(refs.size(), 60);
      for (int i = 0; i < limit; i++) {
        try {
          SyncRecipeDetail r = paprikaClient.getRecipe(refs.get(i).uid());
          if (r != null) {
            details.add(r);
          }
        } catch (Exception e) {
          log.debug("Could not fetch recipe {}: {}", refs.get(i).uid(), e.getMessage());
        }
      }
      return details.stream()
          .map(r -> "• " + r.name() + " (uid: " + r.uid() + ")")
          .collect(Collectors.joining("\n"));
    } catch (PaprikaAuthException e) {
      log.warn("Paprika auth failed: {}", e.getMessage());
      return "Error: " + e.getMessage();
    } catch (Exception e) {
      log.error("Failed to list recipes", e);
      return "Error: " + e.getMessage();
    }
  }

  @Tool(
      name = "search_recipes",
      description =
          "Search recipes by name or by category/tag (e.g. Dinner, Chicken, Desserts). Returns"
              + " matching recipes with full details. Use list_categories to see available tags.")
  public String searchRecipes(
      @ToolParam(
              description =
                  "Search query: recipe name (partial match) or category name (e.g. Chicken, Dinner)",
              required = true)
          String query,
      @ToolParam(
              description =
                  "Max number of recipes to return (default 20). Lower values are faster.",
              required = false)
          Integer limit) {
    try {
      int maxResults = limit != null && limit > 0 ? Math.min(limit, 50) : 20;
      List<SyncCategory> categories = paprikaClient.getCategories();
      Map<String, String> categoryNameToUid =
          categories.stream()
              .collect(Collectors.toMap(c -> c.name().toLowerCase(), SyncCategory::uid, (a, b) -> a));

      String categoryUid = categoryNameToUid.get(query.trim().toLowerCase());
      List<SyncRecipeRef> refs = paprikaClient.getRecipes();
      List<SyncRecipeDetail> matches = new ArrayList<>();

      for (SyncRecipeRef ref : refs) {
        if (matches.size() >= maxResults) {
          break;
        }
        try {
          SyncRecipeDetail r = paprikaClient.getRecipe(ref.uid());
          if (r == null) {
            continue;
          }
          boolean matchesName =
              r.name() != null && r.name().toLowerCase().contains(query.toLowerCase());
          boolean matchesCategory =
              categoryUid != null
                  && r.categories() != null
                  && r.categories().contains(categoryUid);
          if (matchesName || matchesCategory) {
            matches.add(r);
          }
        } catch (Exception e) {
          log.debug("Could not fetch recipe {}: {}", ref.uid(), e.getMessage());
        }
      }

      if (matches.isEmpty()) {
        return "No recipes found matching '" + query + "'.";
      }
      return matches.stream().map(this::formatRecipe).collect(Collectors.joining("\n\n---\n\n"));
    } catch (PaprikaAuthException e) {
      log.warn("Paprika auth failed: {}", e.getMessage());
      return "Error: " + e.getMessage();
    } catch (Exception e) {
      log.error("Failed to search recipes", e);
      return "Error: " + e.getMessage();
    }
  }

  private String formatRecipe(SyncRecipeDetail r) {
    StringBuilder sb = new StringBuilder();
    sb.append("# ").append(r.name()).append("\n\n");
    if (r.description() != null && !r.description().isBlank()) {
      sb.append(r.description()).append("\n\n");
    }
    if (r.prepTime() != null && !r.prepTime().isBlank()) {
      sb.append("**Prep:** ").append(r.prepTime()).append("  ");
    }
    if (r.cookTime() != null && !r.cookTime().isBlank()) {
      sb.append("**Cook:** ").append(r.cookTime()).append("  ");
    }
    if (r.servings() != null && !r.servings().isBlank()) {
      sb.append("**Servings:** ").append(r.servings());
    }
    sb.append("\n\n");
    sb.append("## Ingredients\n\n").append(r.ingredients() != null ? r.ingredients() : "").append("\n\n");
    sb.append("## Directions\n\n").append(r.directions() != null ? r.directions() : "").append("\n\n");
    sb.append("*(uid: ").append(r.uid()).append(")*");
    return sb.toString();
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
