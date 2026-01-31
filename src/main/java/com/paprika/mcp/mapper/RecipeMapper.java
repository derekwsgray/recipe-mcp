package com.paprika.mcp.mapper;

import com.paprika.mcp.model.PaprikaRecipe;
import com.paprika.mcp.model.RecipeInput;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

/** Maps RecipeInput (from MCP/LLM) to PaprikaRecipe (API format). */
@Component
public class RecipeMapper {

  public PaprikaRecipe toPaprikaRecipe(RecipeInput input) {
    String hash = UUID.randomUUID().toString().replace("-", "");

    return new PaprikaRecipe(
        hash,
        hash,
        input.name() != null ? input.name() : "Untitled Recipe",
        input.ingredients() != null ? input.ingredients() : List.of(),
        input.directions() != null ? input.directions() : List.of(),
        input.description() != null ? input.description() : "",
        input.servings() != null ? input.servings() : "",
        input.prepTime() != null ? input.prepTime() : "",
        input.cookTime() != null ? input.cookTime() : "",
        input.source() != null ? input.source() : "",
        input.sourceUrl() != null ? input.sourceUrl() : "");
  }
}
