package dev.loadcoord.loadplanning.adapter.in.web;


import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;

import dev.loadcoord.loadplanning.application.TripNotFoundException;
import dev.loadcoord.loadplanning.application.TripService;
import dev.loadcoord.loadplanning.domain.Trip;
import dev.loadcoord.loadplanning.domain.TripId;
import dev.loadcoord.loadplanning.domain.TripRuleException;
import dev.loadcoord.loadplanning.domain.Truck;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import java.time.Instant;

@WebMvcTest(TripController.class)
@Import(ApiExceptionHandler.class)
class TripControllerTest {

    private static final Instant NOW = Instant.parse("2026-12-29T08:00:00Z");

    @Autowired
    MockMvcTester mvc;

    @MockitoBean
    TripService service;

    @Test
    void releasingATripReturns201WithTheTrip() {
        var trip = Trip.release(Truck.standard("AB12 CDE"), NOW);
        given(service.release(any())).willReturn(trip.id());
        given(service.get(trip.id())).willReturn(trip);

        assertThat(mvc.post().uri("/api/trips")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"truckPlate": "AB12 CDE"}
                        """))
                .hasStatus(HttpStatus.CREATED)
                .bodyJson()
                .extractingPath("$.status").isEqualTo("RELEASED");
    }


    @Test
    void brokenRuleReturns409() {
        var trip = Trip.release(Truck.standard("AB12 CDE"), NOW);
        willThrow(new TripRuleException("Not enough space: needs 12 rows, truck has 11"))
                .given(service).reserve(any(), any());

        assertThat(mvc.post().uri("/api/trips/{id}/reservations", trip.id().value())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"items": [{"orderNumber": "X1", "siteId": "A", "uk": 24, "eur": 0}]}
                        """))
                .hasStatus(HttpStatus.CONFLICT)
                .bodyJson()
                .extractingPath("$.title").isEqualTo("Trip rule broken");
    }

    @Test
    void unknownTripReturns404() {
        var id = TripId.newId();
        given(service.get(id)).willThrow(new TripNotFoundException(id));

        assertThat(mvc.get().uri("/api/trips/{id}", id.value()))
                .hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void emptyReservationReturns400() {
        assertThat(mvc.post().uri("/api/trips/{id}/reservations", TripId.newId().value())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"items": []}
                        """))
                .hasStatus(HttpStatus.BAD_REQUEST);
    }
}