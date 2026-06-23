package com.example.libraryapi.controller;

import com.example.libraryapi.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping("/{reservationId}/claim")
    public ResponseEntity<String> claim(
            @PathVariable Long reservationId,
            @RequestBody Map<String, Long> body) {
        String result = reservationService.claimReservation(
                reservationId, body.get("employeeId"));
        return ResponseEntity.ok(result);
    }

    @PostMapping("/process-expired")
    public ResponseEntity<String> processExpired() {
        String result = reservationService.processExpired();
        return ResponseEntity.ok(result);
    }
}