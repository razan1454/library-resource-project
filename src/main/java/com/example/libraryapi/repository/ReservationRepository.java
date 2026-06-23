package com.example.libraryapi.repository;


import com.example.libraryapi.model.Reservation;
import com.example.libraryapi.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // Find all expired unclaimed reservations
    List<Reservation> findByStatusAndExpiresAtBefore(
            ReservationStatus status, LocalDateTime now
    );

    // Find active reservation for an employee
    List<Reservation> findByEmployeeIdAndStatus(
            Long employeeId, ReservationStatus status
    );

}
