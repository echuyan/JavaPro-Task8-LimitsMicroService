package org.example.controller;

import org.example.service.LimitService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
public class ReservationController {

    private final LimitService limitService;

    public ReservationController(LimitService limitService) {
        this.limitService = limitService;
    }

    @PostMapping("/limits/reservations/{reservationId}/commit")
    public void commit(@PathVariable String reservationId) {
        limitService.commit(reservationId);
    }

    @PostMapping("/limits/reservations/{reservationId}/rollback")
    public void rollback(@PathVariable String reservationId) {
        limitService.rollback(reservationId);
    }
}