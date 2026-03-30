package com.prmgpregistrationsmi.integrationtest.stage;

import com.prmgpregistrationsmi.model.Event.BaseEvent;
import com.prmgpregistrationsmi.model.Event.EventDAO;
import com.prmgpregistrationsmi.model.Event.EventResponse;
import com.prmgpregistrationsmi.model.Event.EventType;
import com.prmgpregistrationsmi.service.MessageSender;
import com.prmgpregistrationsmi.testhelpers.BaseEventBuilder;
import com.prmgpregistrationsmi.testhelpers.EventDAOBuilder;
import com.prmgpregistrationsmi.utils.UUIDService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTestContextBootstrapper;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.BootstrapWith;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.verify;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@BootstrapWith(SpringBootTestContextBootstrapper.class)
@ExtendWith({SpringExtension.class})
class ReadyToIntegrateStatusesEventIntegrationTest {
    @LocalServerPort
    private int port;

    private WebTestClient restClient;

    @MockitoBean
    MessageSender messageSender;

    @MockitoBean
    Clock clock;

    @Autowired
    private EventDAOBuilder eventDAOBuilder;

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
    void shouldSendEhrRequestEventViaMessageSender() {
        BaseEvent readyToIntegrateStatusesEventRequests = BaseEventBuilder
                .withDefaultEventValues()
                .build();

        EventDAO expectedEventDAO = eventDAOBuilder.withEvent(readyToIntegrateStatusesEventRequests)
                .eventId(UUIDService.buildUUIDStringFromSeed(
                        readyToIntegrateStatusesEventRequests.getConversationId() +
                                EventType.READY_TO_INTEGRATE_STATUSES +
                                readyToIntegrateStatusesEventRequests.getRegistrationEventDateTime())
                )
                .eventType(EventType.READY_TO_INTEGRATE_STATUSES)
                .build();

        EventResponse actualResponseEvent = restClient.post()
                .uri("http://localhost:" + port + "/ready-to-integrate-statuses")
                .bodyValue(readyToIntegrateStatusesEventRequests)
                .exchange()
                .expectStatus().is2xxSuccessful()
                .expectBody(EventResponse.class)
                .returnResult()
                .getResponseBody();

        assertEquals(expectedEventDAO.getEventId(), actualResponseEvent.getEventId());

        verify(messageSender).send(any(EventDAO.class), eq(expectedEventDAO.getEventId()));
    }
}
