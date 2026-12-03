package com.hostel.management.repository;

import com.hostel.management.model.HostelStudent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * HostelRepository Interface
 * 
 * Extends Spring Data JPA's JpaRepository to provide ready-to-use CRUD operations
 * (save, findAll, findById, deleteById, etc.) without writing manual SQL queries.
 */
@Repository
public interface HostelRepository extends JpaRepository<HostelStudent, Long> {

    /**
     * Report 1: Find all students who have pending fees greater than the specified amount (e.g. 0.0).
     * Spring Data JPA automatically generates SQL: SELECT * FROM hostel_students WHERE pending_fees > ?
     */
    List<HostelStudent> findByPendingFeesGreaterThan(Double amount);

    /**
     * Report 2: Find all occupants living in a given room number.
     * Spring Data JPA automatically generates SQL: SELECT * FROM hostel_students WHERE room_number = ?
     */
    List<HostelStudent> findByRoomNumber(String roomNumber);

    /**
     * Report 3: Find all students admitted between a start date and an end date.
     * Spring Data JPA automatically generates SQL: SELECT * FROM hostel_students WHERE admission_date BETWEEN ? AND ?
     */
    List<HostelStudent> findByAdmissionDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * Count how many students are currently assigned to a specific room.
     */
    long countByRoomNumber(String roomNumber);

    /**
     * Find students with zero pending fees (fully paid).
     */
    List<HostelStudent> findByPendingFeesLessThanEqual(Double amount);
}
