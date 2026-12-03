package com.hostel.management.repository;

import com.hostel.management.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * RoomRepository Interface
 *
 * Provides database operations for managing hostel rooms.
 */
@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    /**
     * Find a room by its unique room number.
     */
    Optional<Room> findByRoomNumber(String roomNumber);

    /**
     * Check whether a room number already exists (prevents duplicate room numbers).
     */
    boolean existsByRoomNumber(String roomNumber);
}
