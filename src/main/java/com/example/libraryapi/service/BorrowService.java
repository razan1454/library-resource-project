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
public class BorrowService {

    private final BorrowRepository borrowRepository;
    private final WaitlistEntryRepository waitlistEntryRepository;
    private final ReservationRepository reservationRepository;
    private final EmployeeService employeeService;
    private final ResourceService resourceService;
    private final ResourceRepository resourceRepository;  // ← ADD THIS

    @Transactional
    public String borrowOrJoinWaitlist(Long employeeId, Long resourceId) {
        Employee employee = employeeService.getById(employeeId);
        Resource resource = resourceService.getById(resourceId);

        borrowRepository.findByEmployeeIdAndResourceIdAndReturnedAtIsNull(
                employeeId, resourceId
        ).ifPresent(b -> {
            throw new RuntimeException("Employee already holds this resource");
        });

        if (resource.getAvailableCopies() > 0) {
            resource.setAvailableCopies(resource.getAvailableCopies() - 1);
            resourceRepository.save(resource);  // ← ADD THIS TOO

            Borrow borrow = new Borrow();
            borrow.setEmployee(employee);
            borrow.setResource(resource);
            borrowRepository.save(borrow);

            return "Resource borrowed successfully";
        } else {
            waitlistEntryRepository.findByEmployeeIdAndResourceIdAndStatus(
                    employeeId, resourceId, WaitlistStatus.WAITING
            ).ifPresent(w -> {
                throw new RuntimeException("Employee already on waitlist for this resource");
            });

            int position = waitlistEntryRepository
                    .countByResourceIdAndStatus(resourceId, WaitlistStatus.WAITING) + 1;

            WaitlistEntry entry = new WaitlistEntry();
            entry.setEmployee(employee);
            entry.setResource(resource);
            entry.setPosition(position);
            waitlistEntryRepository.save(entry);

            return "No copies available. Added to waitlist at position " + position;
        }
    }

    @Transactional
    public String returnResource(Long employeeId, Long resourceId) {
        Resource resource = resourceService.getById(resourceId);

        Borrow borrow = borrowRepository
                .findByEmployeeIdAndResourceIdAndReturnedAtIsNull(employeeId, resourceId)
                .orElseThrow(() -> new RuntimeException("No active borrow found for this employee"));

        borrow.setReturnedAt(LocalDateTime.now());
        borrowRepository.save(borrow);

        List<WaitlistEntry> waitlist = waitlistEntryRepository
                .findByResourceIdAndStatusOrderByPositionAsc(resourceId, WaitlistStatus.WAITING);

        if (waitlist.isEmpty()) {
            resource.setAvailableCopies(resource.getAvailableCopies() + 1);
            resourceRepository.save(resource);  // ← ADD THIS
        } else {
            WaitlistEntry next = waitlist.get(0);
            next.setStatus(WaitlistStatus.RESERVED);
            waitlistEntryRepository.save(next);

            Reservation reservation = new Reservation();
            reservation.setEmployee(next.getEmployee());
            reservation.setResource(resource);
            reservation.setWaitlistEntry(next);
            reservation.setExpiresAt(LocalDateTime.now().plusHours(24));
            reservationRepository.save(reservation);
        }

        return "Resource returned successfully";
    }
}