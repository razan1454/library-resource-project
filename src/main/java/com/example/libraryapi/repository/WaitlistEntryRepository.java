package com.example.libraryapi.repository;

import com.example.libraryapi.model.WaitlistEntry;
import com.example.libraryapi.model.WaitlistStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WaitlistEntryRepository extends JpaRepository<WaitlistEntry, Long> {

    // Check if employee is already on this resource's waitlist
    Optional<WaitlistEntry> findByEmployeeIdAndResourceIdAndStatus(
            Long employeeId, Long resourceId, WaitlistStatus status
    );

    // Get full waitlist in FIFO order
    List<WaitlistEntry> findByResourceIdAndStatusOrderByPositionAsc(
            Long resourceId, WaitlistStatus status
    );

    // Count entries to calculate next position
    int countByResourceIdAndStatus(Long resourceId, WaitlistStatus status);

}
