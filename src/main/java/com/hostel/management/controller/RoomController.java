package com.hostel.management.controller;

import com.hostel.management.dto.HostelStudentDTO;
import com.hostel.management.dto.RoomDTO;
import com.hostel.management.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * RoomController Class
 *
 * REST Controller for managing hostel rooms and checking real-time room occupancy.
 * Base URL: /api/v1/rooms
 */
@RestController
@RequestMapping("/api/v1/rooms")
@CrossOrigin(origins = "*")
public class RoomController {

    private final RoomService roomService;

    @Autowired
    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping
    public ResponseEntity<List<RoomDTO>> getAllRooms() {
        return ResponseEntity.ok(roomService.getAllRooms());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoomDTO> getRoomById(@PathVariable Long id) {
        return ResponseEntity.ok(roomService.getRoomById(id));
    }

    @PostMapping
    public ResponseEntity<RoomDTO> addRoom(@Valid @RequestBody RoomDTO dto) {
        return new ResponseEntity<>(roomService.addRoom(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RoomDTO> updateRoom(@PathVariable Long id, @Valid @RequestBody RoomDTO dto) {
        return ResponseEntity.ok(roomService.updateRoom(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteRoom(@PathVariable Long id) {
        roomService.deleteRoom(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Room with ID " + id + " has been successfully deleted.");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/occupants")
    public ResponseEntity<List<HostelStudentDTO>> getRoomOccupants(@PathVariable Long id) {
        return ResponseEntity.ok(roomService.getRoomOccupants(id));
    }
}
