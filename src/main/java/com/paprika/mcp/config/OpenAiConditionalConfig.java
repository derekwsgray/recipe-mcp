package com.paprika.mcp.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

/**
 * Loads .env from the JAR directory or current working directory, then disables
 * OpenAI ChatModel autoconfiguration when OPENAI_API_KEY is not set. This allows
 * the MCP server to work when .env sits beside the JAR (e.g. build/libs/.env)
 * even if the process wasn't started with env vars exported.
 */
public class OpenAiConditionalConfig implements EnvironmentPostProcessor {

  private static final String OPENAI_API_KEY = "OPENAI_API_KEY";
  private static final String SPRING_AI_MODEL_CHAT = "spring.ai.model.chat";
  private static final String DOTENV_SOURCE = "dotenv";

  @Override
  public void postProcessEnvironment(
      ConfigurableEnvironment environment, SpringApplication application) {
    Map<String, Object> dotenv = loadDotenv();
    if (!dotenv.isEmpty()) {
      environment
          .getPropertySources()
          .addFirst(new MapPropertySource(DOTENV_SOURCE, dotenv));
    }

    String apiKey =
        environment.getProperty(OPENAI_API_KEY, String.class);
    if (apiKey == null || apiKey.isBlank()) {
      apiKey = System.getenv(OPENAI_API_KEY);
    }
    if (apiKey == null || apiKey.isBlank()) {
      environment
          .getPropertySources()
          .addFirst(
              new MapPropertySource(
                  "openai-conditional",
                  Map.of(SPRING_AI_MODEL_CHAT, "none")));
    }
  }

  private Map<String, Object> loadDotenv() {
    Map<String, Object> result = new HashMap<>();
    for (Path dir : new Path[] {
      jarDirectory(),
      Path.of(System.getProperty("user.dir", "."))
    }) {
      Path envFile = dir.resolve(".env");
      if (Files.isRegularFile(envFile)) {
        try {
          Files.readAllLines(envFile).stream()
              .map(String::trim)
              .filter(line -> !line.isEmpty() && !line.startsWith("#"))
              .forEach(line -> {
                int eq = line.indexOf('=');
                if (eq > 0) {
                  String key = line.substring(0, eq).trim();
                  String value = line.substring(eq + 1).trim();
                  if (value.length() >= 2
                      && ((value.startsWith("\"") && value.endsWith("\""))
                          || (value.startsWith("'") && value.endsWith("'")))) {
                    value = value.substring(1, value.length() - 1);
                  }
                  if (key.matches("[A-Za-z_][A-Za-z0-9_]*")) {
                    result.putIfAbsent(key, value);
                  }
                }
              });
          break;
        } catch (IOException ignored) {
          // try next location
        }
      }
    }
    return result;
  }

  private Path jarDirectory() {
    try {
      String raw =
          getClass()
              .getProtectionDomain()
              .getCodeSource()
              .getLocation()
              .toURI()
              .getRawPath();
      // jar:file:/path/to/app.jar!/ -> extract /path/to/app.jar
      String path = raw.contains("!") ? raw.substring(0, raw.indexOf("!")) : raw;
      Path p = Path.of(path);
      return p.toFile().isFile() ? p.getParent() : p;
    } catch (Exception e) {
      return Path.of(System.getProperty("user.dir", "."));
    }
  }
}
