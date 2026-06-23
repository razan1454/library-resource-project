package com.example.libraryapi.service;

import com.example.libraryapi.model.*;
import com.example.libraryapi.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor

public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final WaitlistEntryRepository waitlistEntryRepository;
    private final ResourceRepository resourceRepository;

    @Transactional
    public String claimReservation(Long reservationId, Long employeeId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Reservation not found"));

        // Rule: only the reserved employee can claim
        if (!reservation.getEmployee().getId().equals(employeeId)) {
            throw new RuntimeException("This reservation belongs to a different employee");
        }

        // Rule: cannot claim expired reservation
        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new RuntimeException("Reservation is no longer active");
        }
        if (reservation.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Reservation window has expired");
        }

        reservation.setStatus(ReservationStatus.CLAIMED);
        reservation.getWaitlistEntry().setStatus(WaitlistStatus.CANCELLED);
        reservationRepository.save(reservation);

        return "Reservation claimed successfully";
    }

    @Transactional
    public String processExpired() {
        List<Reservation> expired = reservationRepository
                .findByStatusAndExpiresAtBefore(ReservationStatus.PENDING, LocalDateTime.now());

        for (Reservation reservation : expired) {
            // Mark expired
            reservation.setStatus(ReservationStatus.EXPIRED);
            reservation.getWaitlistEntry().setStatus(WaitlistStatus.CANCELLED);
            reservationRepository.save(reservation);

            Resource resource = reservation.getResource();

            // Find next WAITING person in line
            List<WaitlistEntry> waitlist = waitlistEntryRepository
                    .findByResourceIdAndStatusOrderByPositionAsc(
                            resource.getId(), WaitlistStatus.WAITING
                    );

            if (waitlist.isEmpty()) {
                // No one left — free the copy
                resource.setAvailableCopies(resource.getAvailableCopies() + 1);
                resourceRepository.save(resource);
            } else {
                // Give reservation to next person
                WaitlistEntry next = waitlist.get(0);
                next.setStatus(WaitlistStatus.RESERVED);
                waitlistEntryRepository.save(next);

                Reservation newReservation = new Reservation();
                newReservation.setEmployee(next.getEmployee());
                newReservation.setResource(resource);
                newReservation.setWaitlistEntry(next);
                newReservation.setExpiresAt(LocalDateTime.now().plusHours(24));
                reservationRepository.save(newReservation);
            }
        }

        return "Processed " + expired.size() + " expired reservation(s)";
    }


}
