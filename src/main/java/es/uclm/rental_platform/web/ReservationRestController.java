package es.uclm.rental_platform.web;

import java.time.LocalDate;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import es.uclm.rental_platform.service.ReservationService;

/** Expone las operaciones REST relacionadas con las reservas. */
@RestController
public class ReservationRestController {
    private final ReservationService reservationService;

    public ReservationRestController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/properties/{propertyId}/reservations/unavailable")
    public List<LocalDate> unavailableDates(@PathVariable Long propertyId) {
        return reservationService.unavailableDates(propertyId);
    }
}
