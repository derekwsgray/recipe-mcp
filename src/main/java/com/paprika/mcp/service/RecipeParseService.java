package com.paprika.mcp.service;

import com.paprika.mcp.model.RecipeInput;
import java.util.List;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Service;

/**
 * Uses Spring AI ChatModel to parse raw recipe text or URL content into structured RecipeInput.
 * Only created when ChatModel is available (OPENAI_API_KEY configured).
 */
@Service
@ConditionalOnBean(ChatModel.class)
public class RecipeParseService {

  private final ChatModel chatModel;

  public RecipeParseService(ChatModel chatModel) {
    this.chatModel = chatModel;
  }

  /**
   * Parse raw recipe text into structured RecipeInput.
   *
   * @param rawText recipe content (from webpage, copy-paste, etc.)
   * @return structured recipe or null if parsing fails
   */
  public RecipeInput parseRecipe(String rawText) {
    if (rawText == null || rawText.isBlank()) {
      return null;
    }

    BeanOutputConverter<StructuredRecipeOutput> outputConverter =
        new BeanOutputConverter<>(StructuredRecipeOutput.class);
    String format = outputConverter.getFormat();

    String template =
        """
        You are a recipe extraction assistant. Extract structured recipe data from the provided text.
        Return a JSON object with: name, ingredients (array of strings), directions (array of step strings),
        description, servings, prep_time, cook_time, source, source_url.
        Use empty string for missing optional fields. For ingredients and directions, split into separate list items.

        Extract the recipe from this text:

        {text}

        {format}
        """;

    Prompt prompt =
        new Prompt(
            PromptTemplate.builder()
                .template(template)
                .variables(java.util.Map.of("text", rawText, "format", format))
                .build()
                .createMessage());

    var response = chatModel.call(prompt);
    var generation = response.getResult();
    if (generation == null || generation.getOutput() == null) {
      return null;
    }

    String content = generation.getOutput().getText();
    if (content == null || content.isBlank()) {
      return null;
    }

    StructuredRecipeOutput output = outputConverter.convert(content);
    if (output == null) {
      return null;
    }

    return RecipeInput.builder()
        .name(output.name())
        .ingredients(output.ingredients() != null ? output.ingredients() : List.of())
        .directions(output.directions() != null ? output.directions() : List.of())
        .description(output.description() != null ? output.description() : "")
        .servings(output.servings() != null ? output.servings() : "")
        .prepTime(output.prepTime() != null ? output.prepTime() : "")
        .cookTime(output.cookTime() != null ? output.cookTime() : "")
        .source(output.source() != null ? output.source() : "")
        .sourceUrl(output.sourceUrl() != null ? output.sourceUrl() : "")
        .build();
  }

  private record StructuredRecipeOutput(
      String name,
      List<String> ingredients,
      List<String> directions,
      String description,
      String servings,
      String prepTime,
      String cookTime,
      String source,
      String sourceUrl) {}
}
