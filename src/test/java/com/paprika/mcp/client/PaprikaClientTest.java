package com.paprika.mcp.client;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

class PaprikaClientTest {

  @Test
  void addRecipe_throwsWhenCredentialsNotConfigured() {
    PaprikaClient client =
        new PaprikaClient(
            RestClient.builder().baseUrl("https://www.paprikaapp.com/api/v1"),
            "https://www.paprikaapp.com/api/v1",
            "",
            "",
            new ObjectMapper());

    assertThatThrownBy(
            () ->
                client.addRecipe(
                    new com.paprika.mcp.model.PaprikaRecipe(
                        "hash123",
                        "uid123",
                        "Test",
                        java.util.List.of(),
                        java.util.List.of(),
                        "",
                        "",
                        "",
                        "",
                        "",
                        "")))
        .isInstanceOf(PaprikaAuthException.class)
        .hasMessageContaining("PAPRIKA_EMAIL");
  }
}
