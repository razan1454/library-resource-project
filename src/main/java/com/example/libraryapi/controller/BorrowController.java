package com.example.libraryapi.controller;

import com.example.libraryapi.model.WaitlistEntry;
import com.example.libraryapi.model.WaitlistStatus;
import com.example.libraryapi.repository.WaitlistEntryRepository;
import com.example.libraryapi.service.BorrowService;
import com.example.libraryapi.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resources")
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowService borrowService;
    private final ReservationService reservationService;
    private final WaitlistEntryRepository waitlistEntryRepository;

    @PostMapping("/{resourceId}/borrow")
    public ResponseEntity<String> borrow(
            @PathVariable Long resourceId,
            @RequestBody Map<String, Long> body) {
        String result = borrowService.borrowOrJoinWaitlist(
                body.get("employeeId"), resourceId);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{resourceId}/return")
    public ResponseEntity<String> returnResource(
            @PathVariable Long resourceId,
            @RequestBody Map<String, Long> body) {
        String result = borrowService.returnResource(
                body.get("employeeId"), resourceId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{resourceId}/waitlist")
    public ResponseEntity<List<WaitlistEntry>> getWaitlist(
            @PathVariable Long resourceId) {
        List<WaitlistEntry> waitlist = waitlistEntryRepository
                .findByResourceIdAndStatusOrderByPositionAsc(
                        resourceId, WaitlistStatus.WAITING);
        return ResponseEntity.ok(waitlist);
    }

    @DeleteMapping("/{resourceId}/waitlist/{employeeId}")
    public ResponseEntity<String> leaveWaitlist(
            @PathVariable Long resourceId,
            @PathVariable Long employeeId) {
        WaitlistEntry entry = waitlistEntryRepository
                .findByEmployeeIdAndResourceIdAndStatus(
                        employeeId, resourceId, WaitlistStatus.WAITING)
                .orElseThrow(() -> new RuntimeException("Waitlist entry not found"));
        entry.setStatus(WaitlistStatus.CANCELLED);
        waitlistEntryRepository.save(entry);
        return ResponseEntity.ok("Removed from waitlist");
    }
}