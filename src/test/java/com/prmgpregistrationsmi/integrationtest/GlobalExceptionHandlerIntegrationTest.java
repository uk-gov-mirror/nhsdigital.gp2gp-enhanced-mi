package com.prmgpregistrationsmi.integrationtest;

import com.prmgpregistrationsmi.controller.ApiError;
import com.prmgpregistrationsmi.model.Event.stage.Registrations.RegistrationsEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.List;

import static com.prmgpregistrationsmi.utils.JsonHelper.asJsonString;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GlobalExceptionHandlerIntegrationTest {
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
    void shouldReturn400RequestBodyIsEmpty() {
        RegistrationsEvent emptyRequestBody = new RegistrationsEvent();

        ApiError expectedResponse = new ApiError(
                HttpStatus.BAD_REQUEST,
                "Failed to validate fields",
                List.of(
                        "reportingPracticeOdsCode: must not be empty",
                        "requestingPracticeOdsCode: must not be empty",
                        "payload: must not be null",
                        "reportingSystemSupplier: must not be empty",
                        "conversationId: must not be empty",
                        "registrationEventDateTime: must not be null"
                )
        );

        restClient.post()
                .uri("/registrations")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(emptyRequestBody)
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                .expectBody()
                .json(asJsonString(expectedResponse));
    }

    @Test
    void shouldReturnA400IfJsonIsUnableParse() {
        String requestBody = "{";

        ApiError expectedResponse = new ApiError(
                HttpStatus.BAD_REQUEST,
                "Invalid JSON",
                "Unable to parse JSON"
        );

        restClient.post()
                .uri("/registrations")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .json(asJsonString(expectedResponse));
    }

    @Test
    void shouldReturnA400IfJsonIsUnableMapRequestIntoObject() {
        String requestBody = "{\"registrationEventDateTime\": \"}";

        ApiError expectedResponse = new ApiError(
                HttpStatus.BAD_REQUEST,
                "Invalid JSON",
                "Unable to parse JSON"
        );

        restClient.post()
                .uri("/registrations")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .json(asJsonString(expectedResponse));
    }
}
