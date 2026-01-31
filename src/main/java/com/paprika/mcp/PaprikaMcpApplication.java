package com.paprika.mcp;

import com.paprika.mcp.tools.RecipeTools;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;

@SpringBootApplication
public class PaprikaMcpApplication {

  public static void main(String[] args) {
    SpringApplication.run(PaprikaMcpApplication.class, args);
  }

  @Bean
  public ToolCallbackProvider recipeToolCallbackProvider(RecipeTools recipeTools) {
    return MethodToolCallbackProvider.builder().toolObjects(recipeTools).build();
  }
}
