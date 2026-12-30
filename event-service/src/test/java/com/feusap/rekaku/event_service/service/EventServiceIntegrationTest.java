package com.feusap.rekaku.event_service.service;

import com.feusap.rekaku.event_service.TestcontainersConfiguration;
import com.feusap.rekaku.event_service.domain.EventCategory;
import com.feusap.rekaku.event_service.dto.EventRequest;
import com.feusap.rekaku.event_service.dto.SectionRequest;
import com.feusap.rekaku.event_service.dto.UpdateEventRequest;
import com.feusap.rekaku.event_service.repository.EventRepository;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
public class EventServiceIntegrationTest {
    private EventRequest aRequest() {
        return new EventRequest(
                "Live sur les microservices",
                """
            Dans ce live, je montre comment concevoir de A à Z une architecture distribuée multiservice :
            - rendre les services idempotents ;
            - implémenter une saga orchestrée ;
            - mettre en place un cache distribué avec Redis ;
            - choisir entre communication synchrone et asynchrone entre les services ;
            - protéger l'appelant avec un circuit breaker, et l'appelé avec du rate limiting ;
            - implémenter un serveur MCP ;
            - et enfin, déployer le tout sur Kubernetes avec kind.
            """,
                EventCategory.OTHER,
                "Accor Arena",
                "Paris",
                Instant.now().plus(30, ChronoUnit.DAYS),
                240,
                List.of(
                        new SectionRequest("Fosse", 10, 20, new BigDecimal("49.99")),
                        new SectionRequest("Balcon", 5, 15, new BigDecimal("29.99"))
                )
        );
    }
    private UpdateEventRequest uRequest() {
        return new UpdateEventRequest(
                "Live sur les KEYCLOACK et KUBERNATES",
                """
            Dans ce live, je montre comment concevoir de A à Z une architecture distribuée multiservice :
            - rendre les services idempotents ;
            - implémenter une saga orchestrée ;
            - mettre en place un cache distribué avec Redis ;
            - choisir entre communication synchrone et asynchrone entre les services ;
            - protéger l'appelant avec un circuit breaker, et l'appelé avec du rate limiting ;
            - implémenter un serveur MCP ;
            - et enfin, déployer le tout sur Kubernetes avec kind.
            """,
                EventCategory.OTHER,
                "Camp Nou",
                "Madrid",
                Instant.now().plus(30, ChronoUnit.DAYS),
                200
        );
    }

    @LocalServerPort
    private int port;

    @Autowired
    private EventRepository eventRepository ;

    @BeforeEach
    void setUp(){
        RestAssured.port = port;
        eventRepository.deleteAll();
    }
    @Test
    @DisplayName("POST /api/event return a created event in Postgresql")
    void createEvent(){
        given()
                .contentType(ContentType.JSON)
                .body(aRequest())
                .when()
                .post("/api/event")
                .then()
                .statusCode(201)
                .body("title", equalTo("Live sur les microservices"));
    }
    @Test
    @DisplayName("PUT /api/event/{reference}")
    void updateEvent() {
        // GIVEN : un spectacle qui existe vraiment en base
        String reference =
                given()
                        .contentType(ContentType.JSON)
                        .body(aRequest())                    // ton EventRequest de création
                        .when()
                        .post("/api/event")
                        .then()
                        .statusCode(201)
                        .extract().path("reference");

        // WHEN + THEN : on le modifie
        given()
                .contentType(ContentType.JSON)
                .pathParam("reference", reference)
                .body(uRequest())
                .when()
                .put("/api/event/{reference}")
                .then()
                .statusCode(200)
                .body("reference", equalTo(reference))
                .body("city", equalTo("Madrid"))
                .body("venueName", equalTo("Camp Nou"));
    }
}
