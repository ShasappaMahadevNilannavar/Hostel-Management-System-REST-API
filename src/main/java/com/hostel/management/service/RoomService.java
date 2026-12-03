package com.hostel.management.service;

import com.hostel.management.dto.HostelStudentDTO;
import com.hostel.management.dto.RoomDTO;
import com.hostel.management.exception.ResourceNotFoundException;
import com.hostel.management.model.Room;
import com.hostel.management.repository.HostelRepository;
import com.hostel.management.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * RoomService Class
 *
 * Manages hostel rooms, enforces unique room numbers,
 * prevents shrinking/deleting occupied rooms, and calculates
 * real-time bed occupancy from HostelStudent records.
 */
@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final HostelRepository hostelRepository;
    private final HostelService hostelService;

    @Autowired
    public RoomService(RoomRepository roomRepository, HostelRepository hostelRepository, HostelService hostelService) {
        this.roomRepository = roomRepository;
        this.hostelRepository = hostelRepository;
        this.hostelService = hostelService;
    }

    /**
     * Get all rooms with dynamically calculated occupancy from student records.
     */
    public List<RoomDTO> getAllRooms() {
        return roomRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get a single room by ID.
     */
    public RoomDTO getRoomById(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with ID: " + id));
        return convertToDTO(room);
    }

    /**
     * Add a new room. Prevents duplicate room numbers.
     */
    public RoomDTO addRoom(RoomDTO dto) {
        String roomNumber = dto.getRoomNumber().trim();
        if (roomRepository.existsByRoomNumber(roomNumber)) {
            throw new IllegalArgumentException("Room number '" + roomNumber + "' already exists.");
        }
        if (dto.getRoomCapacity() == null || dto.getRoomCapacity() < 1) {
            throw new IllegalArgumentException("Room capacity must be at least 1.");
        }

        Room room = new Room();
        room.setRoomNumber(roomNumber);
        room.setRoomType(dto.getRoomType().trim());
        room.setRoomCapacity(dto.getRoomCapacity());
        room.setFloor(dto.getFloor() != null ? dto.getFloor().trim() : "");
        room.setDescription(dto.getDescription() != null ? dto.getDescription().trim() : "");

        Room saved = roomRepository.save(room);
        return convertToDTO(saved);
    }

    /**
     * Update an existing room's details.
     * Prevents reducing capacity below current number of occupants.
     */
    public RoomDTO updateRoom(Long id, RoomDTO dto) {
        Room existing = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cannot update. Room not found with ID: " + id));

        String newRoomNumber = dto.getRoomNumber().trim();
        if (!existing.getRoomNumber().equalsIgnoreCase(newRoomNumber)
                && roomRepository.existsByRoomNumber(newRoomNumber)) {
            throw new IllegalArgumentException("Room number '" + newRoomNumber + "' already exists.");
        }

        long occupied = hostelRepository.countByRoomNumber(existing.getRoomNumber());
        if (dto.getRoomCapacity() < occupied) {
            throw new IllegalArgumentException(
                    "Cannot reduce capacity to " + dto.getRoomCapacity() +
                    ". Room currently has " + occupied + " occupant(s).");
        }

        // If room number changed and had occupants, update students' roomNumber? Better: disallow rename if occupied
        if (!existing.getRoomNumber().equalsIgnoreCase(newRoomNumber) && occupied > 0) {
            throw new IllegalArgumentException(
                    "Cannot rename room '" + existing.getRoomNumber() + "' while " + occupied + " student(s) are assigned to it.");
        }

        existing.setRoomNumber(newRoomNumber);
        existing.setRoomType(dto.getRoomType().trim());
        existing.setRoomCapacity(dto.getRoomCapacity());
        existing.setFloor(dto.getFloor() != null ? dto.getFloor().trim() : "");
        existing.setDescription(dto.getDescription() != null ? dto.getDescription().trim() : "");

        Room updated = roomRepository.save(existing);
        return convertToDTO(updated);
    }

    /**
     * Delete a room. Prevents deletion if students are currently assigned to it.
     */
    public void deleteRoom(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cannot delete. Room not found with ID: " + id));

        long occupied = hostelRepository.countByRoomNumber(room.getRoomNumber());
        if (occupied > 0) {
            throw new IllegalArgumentException(
                    "Cannot delete Room " + room.getRoomNumber() + " because " + occupied + " student(s) are currently assigned to it.");
        }
        roomRepository.deleteById(id);
    }

    /**
     * Get all students currently assigned to a specific room ID.
     */
    public List<HostelStudentDTO> getRoomOccupants(Long roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with ID: " + roomId));
        return hostelRepository.findByRoomNumber(room.getRoomNumber())
                .stream()
                .map(hostelService::convertToDTO)
                .collect(Collectors.toList());
    }

    private RoomDTO convertToDTO(Room room) {
        int occupied = (int) hostelRepository.countByRoomNumber(room.getRoomNumber());
        return new RoomDTO(
                room.getRoomId(),
                room.getRoomNumber(),
                room.getRoomType(),
                room.getRoomCapacity(),
                room.getFloor(),
                room.getDescription(),
                occupied
        );
    }
}
