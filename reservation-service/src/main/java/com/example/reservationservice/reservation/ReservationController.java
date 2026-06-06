package com.example.reservationservice.reservation;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reservations")
public class ReservationController {
    private final ReservationService service;

    public ReservationController(ReservationService service) { this.service = service; }

    @GetMapping
    public List<Reservation> list() { return service.list(); }

    @GetMapping("/availability")
    public AvailabilityResponse availability(@RequestParam String berthCode) {
        boolean ok = service.isAvailable(berthCode);
        return new AvailabilityResponse(berthCode, ok);
    }

    @PostMapping
    public Reservation create(@Valid @RequestBody Reservation reservation) {
        return service.create(reservation);
    }

    public record AvailabilityResponse(String berthCode, boolean available) {}
}
