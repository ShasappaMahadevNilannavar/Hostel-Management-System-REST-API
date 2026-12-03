package com.hostel.management.model;

import jakarta.persistence.*;

/**
 * Room Entity Class
 *
 * Represents the "rooms" table in the MySQL database.
 * Tracks room number, type, capacity, and floor details.
 * Occupancy (occupiedBeds, availableBeds, status) is calculated dynamically
 * from the actual HostelStudent records.
 */
@Entity
@Table(name = "rooms")
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "room_id")
    private Long roomId;

    @Column(name = "room_number", nullable = false, unique = true, length = 20)
    private String roomNumber;

    @Column(name = "room_type", nullable = false, length = 50)
    private String roomType; // Single, Double, Triple, Dormitory

    @Column(name = "room_capacity", nullable = false)
    private Integer roomCapacity;

    @Column(name = "floor", length = 20)
    private String floor;

    @Column(name = "description", length = 255)
    private String description;

    public Room() {
    }

    public Room(Long roomId, String roomNumber, String roomType, Integer roomCapacity, String floor, String description) {
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.roomCapacity = roomCapacity;
        this.floor = floor;
        this.description = description;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getRoomType() {
        return roomType;
    }

    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }

    public Integer getRoomCapacity() {
        return roomCapacity;
    }

    public void setRoomCapacity(Integer roomCapacity) {
        this.roomCapacity = roomCapacity;
    }

    public String getFloor() {
        return floor;
    }

    public void setFloor(String floor) {
        this.floor = floor;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
