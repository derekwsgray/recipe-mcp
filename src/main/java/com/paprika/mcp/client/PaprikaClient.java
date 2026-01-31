package com.paprika.mcp.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.paprika.mcp.model.PaprikaRecipe;
import com.paprika.mcp.model.SyncApiResponse;
import com.paprika.mcp.model.SyncCategory;
import com.paprika.mcp.model.SyncRecipeDetail;
import com.paprika.mcp.model.SyncRecipePayload;
import com.paprika.mcp.model.SyncRecipeRef;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Base64;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

/**
 * Client for the Paprika Recipe Manager sync API. Uses Basic auth and
 * POST /sync/recipe/{uid}/ with multipart/form-data (gzipped JSON).
 */
@Component
public class PaprikaClient {

  private static final Logger log = LoggerFactory.getLogger(PaprikaClient.class);
  private static final DateTimeFormatter CREATED_FORMAT =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  private final RestClient restClient;
  private final String baseUrl;
  private final String email;
  private final String password;
  private final ObjectMapper objectMapper;

  public PaprikaClient(
      RestClient.Builder restClientBuilder,
      @Value("${paprika.api.base-url:https://www.paprikaapp.com/api/v1}") String baseUrl,
      @Value("${PAPRIKA_EMAIL:}") String email,
      @Value("${PAPRIKA_PASSWORD:}") String password,
      ObjectMapper objectMapper) {
    this.baseUrl = baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
    this.email = email;
    this.password = password;
    this.objectMapper = objectMapper;
    String basicAuth =
        Base64.getEncoder()
            .encodeToString((email + ":" + password).getBytes(StandardCharsets.UTF_8));
    this.restClient =
        restClientBuilder
            .baseUrl(this.baseUrl)
            .defaultHeader("User-Agent", "Paprika3-MCP-Server/0.0.1")
            .defaultHeader("Authorization", "Basic " + basicAuth)
            .build();
  }

  /**
   * Upload a recipe to Paprika via the sync API.
   *
   * @param recipe the recipe to upload
   * @return the recipe uid
   */
  public String addRecipe(PaprikaRecipe recipe) {
    ensureCredentials();

    PaprikaRecipe recipeWithIds = ensureRecipeIds(recipe);
    SyncRecipePayload payload = toSyncPayload(recipeWithIds);
    Map<String, Object> payloadMap = toJsonMap(payload);
    String hash = computeHash(payloadMap);
    payloadMap.put("hash", hash);

    byte[] gzipped = gzip(payloadMap);

    MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
    body.add(
        "data",
        new ByteArrayResource(gzipped) {
          @Override
          public String getFilename() {
            return "data.gz";
          }
        });

    restClient
        .post()
        .uri("sync/recipe/{uid}/", payload.uid())
        .contentType(MediaType.MULTIPART_FORM_DATA)
        .body(body)
        .retrieve()
        .toBodilessEntity();

    log.info("Recipe added to Paprika: {}", payload.name());
    return payload.uid();
  }

  /**
   * List all recipe references (uid + hash).
   */
  public List<SyncRecipeRef> getRecipes() {
    ensureCredentials();
    SyncApiResponse<List<SyncRecipeRef>> response =
        restClient
            .get()
            .uri("sync/recipes/")
            .retrieve()
            .body(
                new ParameterizedTypeReference<SyncApiResponse<List<SyncRecipeRef>>>() {});
    return handleResponse(response, List.of());
  }

  /**
   * Fetch a single recipe by uid.
   */
  public SyncRecipeDetail getRecipe(String uid) {
    ensureCredentials();
    SyncApiResponse<SyncRecipeDetail> response =
        restClient
            .get()
            .uri("sync/recipe/{uid}/", uid)
            .retrieve()
            .body(new ParameterizedTypeReference<SyncApiResponse<SyncRecipeDetail>>() {});
    return handleResponse(response, null);
  }

  /**
   * List all categories (tags).
   */
  public List<SyncCategory> getCategories() {
    ensureCredentials();
    SyncApiResponse<List<SyncCategory>> response =
        restClient
            .get()
            .uri("sync/categories/")
            .retrieve()
            .body(
                new ParameterizedTypeReference<SyncApiResponse<List<SyncCategory>>>() {});
    return handleResponse(response, List.of());
  }

  private void ensureCredentials() {
    if (email == null || email.isBlank() || password == null || password.isBlank()) {
      throw new PaprikaAuthException(
          "Paprika credentials not configured. Set PAPRIKA_EMAIL and PAPRIKA_PASSWORD environment variables.");
    }
  }

  private <T> T handleResponse(SyncApiResponse<T> response, T defaultValue) {
    if (response == null) {
      return defaultValue;
    }
    if (response.error() != null) {
      throw new PaprikaAuthException(
          "Paprika API error: " + response.error().message());
    }
    return response.result() != null ? response.result() : defaultValue;
  }

  private PaprikaRecipe ensureRecipeIds(PaprikaRecipe recipe) {
    String uid = recipe.uid();
    String hash = recipe.hash();

    if (uid == null || uid.isBlank()) {
      uid = UUID.randomUUID().toString().toUpperCase().replace("-", "");
      uid = formatUid(uid);
    }
    if (hash == null || hash.isBlank()) {
      hash = UUID.randomUUID().toString().replace("-", "");
    }

    return new PaprikaRecipe(
        hash,
        uid,
        recipe.name(),
        recipe.ingredients(),
        recipe.directions(),
        recipe.description(),
        recipe.servings(),
        recipe.prepTime(),
        recipe.cookTime(),
        recipe.source(),
        recipe.sourceUrl());
  }

  private static String formatUid(String uid) {
    if (uid != null && uid.length() == 32 && !uid.contains("-")) {
      return (uid.substring(0, 8)
              + "-"
              + uid.substring(8, 12)
              + "-"
              + uid.substring(12, 16)
              + "-"
              + uid.substring(16, 20)
              + "-"
              + uid.substring(20))
          .toUpperCase();
    }
    return uid != null ? uid.toUpperCase() : "";
  }

  private SyncRecipePayload toSyncPayload(PaprikaRecipe r) {
    String uid = r.uid();
    if (uid != null && uid.length() == 32 && !uid.contains("-")) {
      uid = formatUid(uid);
    } else if (uid == null || uid.isBlank()) {
      uid = UUID.randomUUID().toString().toUpperCase();
    }

    String ingredients =
        r.ingredients() != null ? String.join("\n", r.ingredients()) : "";
    String directions =
        r.directions() != null ? String.join("\n", r.directions()) : "";

    return new SyncRecipePayload(
        uid,
        "", // hash computed separately
        nullToEmpty(r.name()),
        ingredients,
        directions,
        nullToEmpty(r.description()),
        nullToEmpty(r.servings()),
        nullToEmpty(r.prepTime()),
        nullToEmpty(r.cookTime()),
        nullToEmpty(r.source()),
        nullToEmpty(r.sourceUrl()),
        "",
        0,
        "Easy",
        LocalDateTime.now().format(CREATED_FORMAT),
        "",
        0,
        "",
        "",
        "",
        null,
        false,
        List.of());
  }

  private static String nullToEmpty(String s) {
    return s != null ? s : "";
  }

  private Map<String, Object> toJsonMap(SyncRecipePayload p) {
    Map<String, Object> m = new TreeMap<>();
    m.put("uid", p.uid());
    m.put("hash", p.hash());
    m.put("name", p.name());
    m.put("ingredients", p.ingredients());
    m.put("directions", p.directions());
    m.put("description", p.description());
    m.put("servings", p.servings());
    m.put("prep_time", p.prepTime());
    m.put("cook_time", p.cookTime());
    m.put("source", p.source());
    m.put("source_url", p.sourceUrl());
    m.put("notes", p.notes());
    m.put("rating", p.rating());
    m.put("difficulty", p.difficulty());
    m.put("created", p.created());
    m.put("image_url", p.imageUrl());
    m.put("on_favorites", p.onFavorites());
    m.put("photo_hash", p.photoHash());
    m.put("photo", p.photo());
    m.put("nutritional_info", p.nutritionalInfo());
    m.put("scale", p.scale());
    m.put("deleted", p.deleted());
    m.put("categories", p.categories());
    return m;
  }

  private String computeHash(Map<String, Object> payloadMap) {
    Map<String, Object> m = new TreeMap<>(payloadMap);
    m.remove("hash");
    try {
      String json = objectMapper.writeValueAsString(m);
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      byte[] hashBytes = digest.digest(json.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(hashBytes);
    } catch (Exception e) {
      throw new RuntimeException("Failed to compute recipe hash", e);
    }
  }

  private byte[] gzip(Map<String, Object> data) {
    try {
      String json = objectMapper.writeValueAsString(data);
      java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
      try (java.util.zip.GZIPOutputStream gzipOut =
          new java.util.zip.GZIPOutputStream(baos)) {
        gzipOut.write(json.getBytes(StandardCharsets.UTF_8));
      }
      return baos.toByteArray();
    } catch (Exception e) {
      throw new RuntimeException("Failed to gzip recipe", e);
    }
  }
}
