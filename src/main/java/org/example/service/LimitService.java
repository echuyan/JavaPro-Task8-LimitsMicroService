package org.example.service;

import org.example.dto.LimitDtoRq;
import org.example.dto.ReservationDtoRq;
import org.example.dto.SetDefaultLimitDtoRq;
import org.example.entity.LimitReservationEntity;
import org.example.entity.UserLimitEntity;
import org.example.helpers.ReservationStatus;
import org.example.repository.LimitReservationRepository;
import org.example.repository.UserLimitRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
public class LimitService {

    private final UserLimitRepository userLimitRepository;
    private final LimitReservationRepository reservationRepository;

    private final BigDecimal defaultDailyLimit;

    public LimitService(
            UserLimitRepository userLimitRepository,
            LimitReservationRepository reservationRepository,
            @Value("${limits.default-daily:10000.00}") BigDecimal defaultDailyLimit
    ) {
        this.userLimitRepository = userLimitRepository;
        this.reservationRepository = reservationRepository;
        this.defaultDailyLimit = defaultDailyLimit;
    }

    @Transactional
    public LimitDtoRq getOrCreate(long userId) {
        UserLimitEntity limit = userLimitRepository.findById(userId).orElseGet(() -> {
            UserLimitEntity created = new UserLimitEntity(
                    userId,
                    defaultDailyLimit,
                    defaultDailyLimit,
                    Instant.now()
            );
            return userLimitRepository.save(created);
        });

        return new LimitDtoRq(limit.getUserId(), limit.getDailyLimit(), limit.getDefaultDailyLimit());
    }

    @Transactional
    public LimitDtoRq setDefaultLimit(long userId, SetDefaultLimitDtoRq req) {
        if (req == null || req.getDefaultLimit() == null || req.getDefaultLimit().signum() <= 0) {
            throw new IllegalArgumentException("defaultDailyLimit must be positive");
        }

        UserLimitEntity limit = userLimitRepository.findById(userId).orElseGet(() ->
                userLimitRepository.save(new UserLimitEntity(userId, defaultDailyLimit, defaultDailyLimit, Instant.now()))
        );

        limit.setDefaultDailyLimit(req.getDefaultLimit());
        limit.setUpdated(Instant.now());
        UserLimitEntity saved = userLimitRepository.save(limit);

        return new LimitDtoRq(saved.getUserId(), saved.getDailyLimit(), saved.getDefaultDailyLimit());
    }

    @Transactional
    public LimitDtoRq reserve(long userId, ReservationDtoRq req) {
        if (req == null || req.getReservationId() == null || req.getReservationId().isBlank()) {
            throw new IllegalArgumentException("reservationId is required");
        }
        if (req.getAmount() == null || req.getAmount().signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }

        LimitReservationEntity existing = reservationRepository.findById(req.getReservationId()).orElse(null);
        if (existing != null) {
            UserLimitEntity limit = userLimitRepository.findById(existing.getUserId())
                    .orElseThrow(() -> new IllegalArgumentException("Limit not found for userId=" + existing.getUserId()));
            return new LimitDtoRq(limit.getUserId(), limit.getDailyLimit(), limit.getDefaultDailyLimit());
        }

        UserLimitEntity limit = userLimitRepository.findById(userId).orElseGet(() ->
                userLimitRepository.save(new UserLimitEntity(userId, defaultDailyLimit, defaultDailyLimit, Instant.now()))
        );

        if (limit.getDailyLimit().compareTo(req.getAmount()) < 0) {
            throw new IllegalStateException("Daily limit exceeded. Available=" + limit.getDailyLimit() + ", required=" + req.getAmount());
        }

        limit.setDailyLimit(limit.getDailyLimit().subtract(req.getAmount()));
        limit.setUpdated(Instant.now());
        userLimitRepository.save(limit);

        LimitReservationEntity reservation = new LimitReservationEntity(
                req.getReservationId(),
                userId,
                req.getAmount(),
                ReservationStatus.RESERVED,
                Instant.now()
        );
        reservationRepository.save(reservation);

        return new LimitDtoRq(limit.getUserId(), limit.getDailyLimit(), limit.getDefaultDailyLimit());
    }

    @Transactional
    public void commit(String reservationId) {
        LimitReservationEntity res = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + reservationId));

        if (res.getStatus() == ReservationStatus.COMMITED) {
            return;
        }
        if (res.getStatus() == ReservationStatus.ROLLED_BACK) {
            throw new IllegalStateException("Reservation already rolled back: " + reservationId);
        }

        res.setStatus(ReservationStatus.COMMITED);
        reservationRepository.save(res);
    }

    @Transactional
    public void rollback(String reservationId) {
        LimitReservationEntity res = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + reservationId));

        if (res.getStatus() == ReservationStatus.ROLLED_BACK) {
            return;
        }
        if (res.getStatus() == ReservationStatus.COMMITED) {
            throw new IllegalStateException("Reservation already committed, cannot rollback: " + reservationId);
        }

        UserLimitEntity limit = userLimitRepository.findById(res.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Limit not found for userId=" + res.getUserId()));

        limit.setDailyLimit(limit.getDailyLimit().add(res.getAmount()));
        limit.setUpdated(Instant.now());
        userLimitRepository.save(limit);

        res.setStatus(ReservationStatus.ROLLED_BACK);
        reservationRepository.save(res);
    }

    @Transactional
    public int resetAllDailyLimitsToDefault() {
        var all = userLimitRepository.findAll();
        for (UserLimitEntity l : all) {
            l.setDailyLimit(l.getDefaultDailyLimit());
            l.setUpdated(Instant.now());
        }
        userLimitRepository.saveAll(all);
        return all.size();
    }

}