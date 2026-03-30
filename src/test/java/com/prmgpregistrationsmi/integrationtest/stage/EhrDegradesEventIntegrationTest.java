package com.prmgpregistrationsmi.integrationtest.stage;

import com.prmgpregistrationsmi.model.Event.DegradesEventDAO;
import com.prmgpregistrationsmi.model.Event.EventResponse;
import com.prmgpregistrationsmi.model.Event.EventType;
import com.prmgpregistrationsmi.model.Event.stage.EhrDegrades.EhrDegradesEvent;
import com.prmgpregistrationsmi.service.MessageSender;
import com.prmgpregistrationsmi.testhelpers.DegradesEventDAOBuilder;
import com.prmgpregistrationsmi.testhelpers.stage.EhrDegradesEventBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.verify;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class EhrDegradesEventIntegrationTest {
    @LocalServerPort
    private int port;

    private WebTestClient restClient;

    @MockitoBean
    MessageSender messageSender;

    @MockitoBean
    Clock clock;

    @Autowired
    DegradesEventDAOBuilder degradesEventDAOBuilder;

    @BeforeEach
    public void setup() {
        this.restClient = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();

        Clock mockClock = Clock.fixed(LocalDateTime.of(1990, 03, 3, 0, 0, 0).toInstant(ZoneOffset.of("Z")), ZoneId.systemDefault());
        doReturn(mockClock.instant()).when(clock).instant();
        doReturn(mockClock.getZone()).when(clock).getZone();
    }

    @Test
    void shouldSendEhrDegradeEventViaMessageSender() {
        EhrDegradesEvent ehrDegradesEvent = EhrDegradesEventBuilder
                .withDefaultEventValues()
                .build();

        EventResponse actualResponseEvent = restClient.post()
                .uri("http://localhost:" + port + "/ehr-degrades")
                .bodyValue(ehrDegradesEvent)
                .exchange()
                .expectStatus().is2xxSuccessful()
                .expectBody(EventResponse.class)
                .returnResult()
                .getResponseBody();

        DegradesEventDAO expectedDegradesEventDAO = degradesEventDAOBuilder.withDegradesEvent(ehrDegradesEvent)
                .eventType(EventType.DEGRADES)
                .eventId(actualResponseEvent.getEventId())
                .build();

        verify(messageSender).send(any(DegradesEventDAO.class), eq(expectedDegradesEventDAO.getEventId()));
    }
}
