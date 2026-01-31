package com.paprika.mcp.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.paprika.mcp.model.PaprikaRecipe;
import com.paprika.mcp.model.RecipeInput;
import java.util.List;
import org.junit.jupiter.api.Test;

class RecipeMapperTest {

  private final RecipeMapper mapper = new RecipeMapper();

  @Test
  void toPaprikaRecipe_mapsAllFields() {
    RecipeInput input =
        RecipeInput.builder()
            .name("Test Recipe")
            .ingredients(List.of("1 cup flour", "2 eggs"))
            .directions(List.of("Mix ingredients", "Bake at 350"))
            .description("A test recipe")
            .servings("4")
            .prepTime("15 min")
            .cookTime("30 min")
            .source("Test Source")
            .sourceUrl("https://example.com")
            .build();

    PaprikaRecipe result = mapper.toPaprikaRecipe(input);

    assertThat(result.name()).isEqualTo("Test Recipe");
    assertThat(result.ingredients()).containsExactly("1 cup flour", "2 eggs");
    assertThat(result.directions()).containsExactly("Mix ingredients", "Bake at 350");
    assertThat(result.description()).isEqualTo("A test recipe");
    assertThat(result.servings()).isEqualTo("4");
    assertThat(result.prepTime()).isEqualTo("15 min");
    assertThat(result.cookTime()).isEqualTo("30 min");
    assertThat(result.source()).isEqualTo("Test Source");
    assertThat(result.sourceUrl()).isEqualTo("https://example.com");
    assertThat(result.hash()).isNotBlank().doesNotContain("-");
    assertThat(result.uid()).isEqualTo(result.hash());
  }

  @Test
  void toPaprikaRecipe_handlesNullOptionalFields() {
    RecipeInput input = RecipeInput.builder().name("Minimal Recipe").build();

    PaprikaRecipe result = mapper.toPaprikaRecipe(input);

    assertThat(result.name()).isEqualTo("Minimal Recipe");
    assertThat(result.ingredients()).isEmpty();
    assertThat(result.directions()).isEmpty();
    assertThat(result.description()).isEmpty();
    assertThat(result.servings()).isEmpty();
    assertThat(result.prepTime()).isEmpty();
    assertThat(result.cookTime()).isEmpty();
    assertThat(result.source()).isEmpty();
    assertThat(result.sourceUrl()).isEmpty();
  }

  @Test
  void toPaprikaRecipe_usesUntitledForNullName() {
    RecipeInput input =
        RecipeInput.builder()
            .name(null)
            .ingredients(List.of())
            .directions(List.of())
            .build();

    PaprikaRecipe result = mapper.toPaprikaRecipe(input);

    assertThat(result.name()).isEqualTo("Untitled Recipe");
  }
}
