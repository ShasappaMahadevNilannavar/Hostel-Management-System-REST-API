package com.hostel.management.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * RoomDTO
 *
 * Transfers room configuration along with dynamically calculated
 * occupancy metrics (occupiedBeds, availableBeds, roomStatus).
 */
public class RoomDTO {

    private Long roomId;

    @NotBlank(message = "Room number cannot be empty.")
    private String roomNumber;

    @NotBlank(message = "Room type cannot be empty.")
    private String roomType;

    @NotNull(message = "Room capacity is required.")
    @Min(value = 1, message = "Room capacity must be at least 1 bed.")
    private Integer roomCapacity;

    private String floor;
    private String description;

    // Calculated dynamically from actual HostelStudent records
    private Integer occupiedBeds;
    private Integer availableBeds;
    private String roomStatus; // AVAILABLE, PARTIALLY_OCCUPIED, FULL

    public RoomDTO() {
    }

    public RoomDTO(Long roomId, String roomNumber, String roomType, Integer roomCapacity,
                   String floor, String description, Integer occupiedBeds) {
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.roomCapacity = roomCapacity;
        this.floor = floor;
        this.description = description;
        this.occupiedBeds = occupiedBeds != null ? occupiedBeds : 0;
        this.availableBeds = Math.max(0, (roomCapacity != null ? roomCapacity : 0) - this.occupiedBeds);
        if (this.occupiedBeds == 0) {
            this.roomStatus = "AVAILABLE";
        } else if (this.occupiedBeds >= (roomCapacity != null ? roomCapacity : 0)) {
            this.roomStatus = "FULL";
        } else {
            this.roomStatus = "PARTIALLY_OCCUPIED";
        }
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

    public Integer getOccupiedBeds() {
        return occupiedBeds;
    }

    public void setOccupiedBeds(Integer occupiedBeds) {
        this.occupiedBeds = occupiedBeds;
    }

    public Integer getAvailableBeds() {
        return availableBeds;
    }

    public void setAvailableBeds(Integer availableBeds) {
        this.availableBeds = availableBeds;
    }

    public String getRoomStatus() {
        return roomStatus;
    }

    public void setRoomStatus(String roomStatus) {
        this.roomStatus = roomStatus;
    }
}
