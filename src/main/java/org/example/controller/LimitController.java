package org.example.controller;

import org.example.dto.LimitDtoRq;
import org.example.dto.ReservationDtoRq;
import org.example.dto.SetDefaultLimitDtoRq;
import org.example.service.LimitService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
public class LimitController {

    private final LimitService limitService;

    public LimitController(LimitService limitService) {
        this.limitService = limitService;
    }

    @GetMapping("/limits/{userId}")
    public LimitDtoRq getOrCreate(@PathVariable long userId) {
        return limitService.getOrCreate(userId);
    }

    @PostMapping("/limits/{userId}/reserve")
    public LimitDtoRq reserve(@PathVariable long userId, @RequestBody ReservationDtoRq req) {
        return limitService.reserve(userId, req);
    }

    @PutMapping("/limits/{userId}/default")
    public LimitDtoRq setDefault(@PathVariable long userId, @RequestBody SetDefaultLimitDtoRq req) {
        return limitService.setDefaultLimit(userId, req);
    }
}