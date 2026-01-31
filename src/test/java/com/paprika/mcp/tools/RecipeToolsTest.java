package com.paprika.mcp.tools;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.paprika.mcp.client.PaprikaClient;
import com.paprika.mcp.mapper.RecipeMapper;
import com.paprika.mcp.model.RecipeInput;
import com.paprika.mcp.service.RecipeParseService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

class RecipeToolsTest {

  private PaprikaClient paprikaClient;
  private RecipeMapper recipeMapper;
  private RecipeParseService recipeParseService;
  private RecipeTools recipeTools;

  @BeforeEach
  void setUp() {
    paprikaClient = mock(PaprikaClient.class);
    recipeMapper = new RecipeMapper();
    recipeParseService = mock(RecipeParseService.class);
    recipeTools =
        new RecipeTools(
            paprikaClient,
            recipeMapper,
            recipeParseService,
            RestClient.builder());
  }

  @Test
  void addRecipe_returnsSuccessMessage() {
    when(paprikaClient.addRecipe(any())).thenReturn("abc123");

    String result =
        recipeTools.addRecipe(
            "Chocolate Cake",
            List.of("flour", "sugar", "cocoa"),
            List.of("Mix", "Bake"),
            "Delicious cake",
            "8",
            "15 min",
            "45 min",
            "Grandma",
            "https://example.com");

    assertThat(result).contains("Chocolate Cake").contains("abc123").contains("successfully");
  }

  @Test
  void addRecipe_handlesNullOptionalParams() {
    when(paprikaClient.addRecipe(any())).thenReturn("hash456");

    String result = recipeTools.addRecipe("Simple Recipe", null, null, null, null, null, null, null, null);

    assertThat(result).contains("Simple Recipe").contains("successfully");
  }

  @Test
  void parseAndAddRecipe_returnsSuccessWhenParseSucceeds() {
    when(recipeParseService.parseRecipe(any()))
        .thenReturn(
            RecipeInput.builder()
                .name("Parsed Recipe")
                .ingredients(List.of("a", "b"))
                .directions(List.of("step 1"))
                .build());
    when(paprikaClient.addRecipe(any())).thenReturn("parsed123");

    String result = recipeTools.parseAndAddRecipe("Recipe text here");

    assertThat(result).contains("Parsed Recipe").contains("parsed123").contains("parsed and added");
  }

  @Test
  void parseAndAddRecipe_returnsErrorWhenParseFails() {
    when(recipeParseService.parseRecipe(any())).thenReturn(null);

    String result = recipeTools.parseAndAddRecipe("Invalid text");

    assertThat(result).contains("Could not parse");
  }

  @Test
  void parseAndAddRecipe_returnsErrorWhenOpenAiNotConfigured() {
    RecipeTools toolsWithoutParseService =
        new RecipeTools(
            paprikaClient,
            recipeMapper,
            null, // no RecipeParseService when OPENAI_API_KEY not set
            RestClient.builder());

    String result = toolsWithoutParseService.parseAndAddRecipe("Recipe text");

    assertThat(result).contains("OPENAI_API_KEY").contains("not configured");
  }
}
