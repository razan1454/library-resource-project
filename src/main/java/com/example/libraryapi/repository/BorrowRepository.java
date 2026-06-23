package com.example.libraryapi.repository;


import com.example.libraryapi.model.Borrow;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

    public interface BorrowRepository extends JpaRepository<Borrow, Long> {

        // Check if employee already holds this resource
        Optional<Borrow> findByEmployeeIdAndResourceIdAndReturnedAtIsNull(
                Long employeeId, Long resourceId
        );

        // Find all active borrows by employee
        java.util.List<Borrow> findByEmployeeIdAndReturnedAtIsNull(Long employeeId);

}
