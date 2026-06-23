package com.example.libraryapi.controller;

import com.example.libraryapi.model.*;
import com.example.libraryapi.repository.BorrowRepository;
import com.example.libraryapi.repository.ReservationRepository;
import com.example.libraryapi.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;
    private final BorrowRepository borrowRepository;
    private final ReservationRepository reservationRepository;

    @PostMapping
    public ResponseEntity<Employee> create(@RequestBody Map<String, String> body) {
        Employee employee = employeeService.createEmployee(
                body.get("name"),
                body.get("email"));
        return ResponseEntity.status(201).body(employee);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Employee> getById(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.getById(id));
    }

    @GetMapping("/{id}/activity")
    public ResponseEntity<Map<String, Object>> getActivity(@PathVariable Long id) {
        Employee employee = employeeService.getById(id);
        List<Borrow> borrows = borrowRepository.findByEmployeeIdAndReturnedAtIsNull(id);
        List<Reservation> reservations = reservationRepository.findByEmployeeIdAndStatus(
                id, ReservationStatus.PENDING);
        return ResponseEntity.ok(Map.of(
                "employee", employee,
                "activeBorrows", borrows,
                "pendingReservations", reservations));
    }
}