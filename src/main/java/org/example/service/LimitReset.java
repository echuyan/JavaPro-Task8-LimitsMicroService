package org.example.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class LimitReset {

    private final LimitService limitService;
    private final String zone;

    public LimitReset(LimitService limitService,
                         @Value("${app.timezone:Europe/Moscow}") String zone) {
        this.limitService = limitService;
        this.zone = zone;
    }

    @Scheduled(cron = "0 0 0 * * *", zone = "Europe/Moscow")
    public void resetDailyLimits() {
        int updated = limitService.resetAllDailyLimitsToDefault();
        System.out.println("[LimitReset] Reset done. Users updated=" + updated);
    }
}