package com.prmgpregistrationsmi.integrationtest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApplicationIntegrationTest {
    @LocalServerPort
    private int port;

    private WebTestClient restClient;

    @BeforeEach
    void setUp() {
        this.restClient = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();
    }

    @Test
    void applicationIsHealthy() {
        restClient.get()
                .uri("/_status")
                .exchange()
                .expectStatus().is2xxSuccessful()
                .expectBody()
                .jsonPath("$.status").isEqualTo("UP");
    }

    @Test
    void respondsWithSecurityHeaders() {
        HttpHeaders responseHeaders = restClient.post()
                .uri("/registrations")
                .bodyValue("{}")
                .exchange()
                .expectStatus().is4xxClientError() // endpoint rejects body, but headers are still present
                .expectBody()
                .returnResult()
                .getResponseHeaders();

        assertThat(responseHeaders.getCacheControl()).isEqualTo("no-cache, no-store, max-age=0, must-revalidate");
        assertThat(responseHeaders.get("X-XSS-Protection")).contains("1; mode=block");
    }

}
