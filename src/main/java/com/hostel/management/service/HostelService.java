package com.hostel.management.service;

import com.hostel.management.dto.HostelStudentDTO;
import com.hostel.management.exception.ResourceNotFoundException;
import com.hostel.management.model.HostelStudent;
import com.hostel.management.model.Room;
import com.hostel.management.repository.HostelRepository;
import com.hostel.management.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * HostelService Class
 *
 * Contains business logic and validation rules for HostelStudent management:
 * - Automatic pending fees calculation: PendingFees = TotalFees - FeesPaid
 * - Fee & date validations
 * - Room capacity enforcement when assigning students to registered rooms
 * - Existence checks (throws ResourceNotFoundException -> 404 Not Found)
 */
@Service
public class HostelService {

    private final HostelRepository hostelRepository;
    private final RoomRepository roomRepository;

    @Autowired
    public HostelService(HostelRepository hostelRepository, RoomRepository roomRepository) {
        this.hostelRepository = hostelRepository;
        this.roomRepository = roomRepository;
    }

    /**
     * Get all students enrolled in the hostel.
     */
    public List<HostelStudentDTO> getAllStudents() {
        return hostelRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get a specific student by their unique ID.
     */
    public HostelStudentDTO getStudentById(Long id) {
        HostelStudent student = hostelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
        return convertToDTO(student);
    }

    /**
     * Add a new student to the hostel.
     * Enforces room capacity if the room is registered in the rooms table,
     * validates fees, and calculates pending fees automatically.
     */
    public HostelStudentDTO addStudent(HostelStudentDTO dto) {
        validateStudentData(dto);

        String roomNo = dto.getRoomNumber().trim();
        validateRoomCapacity(roomNo);

        HostelStudent student = convertToEntity(dto);
        student.setRoomNumber(roomNo);
        student.setPendingFees(dto.getTotalFees() - dto.getFeesPaid());

        HostelStudent savedStudent = hostelRepository.save(student);
        return convertToDTO(savedStudent);
    }

    /**
     * Update an existing student's details.
     * Note: Editing a student record never creates a fake FeePayment transaction.
     */
    public HostelStudentDTO updateStudent(Long id, HostelStudentDTO dto) {
        HostelStudent existingStudent = hostelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cannot update. Student not found with ID: " + id));

        validateStudentData(dto);

        String newRoomNo = dto.getRoomNumber().trim();
        if (!existingStudent.getRoomNumber().equalsIgnoreCase(newRoomNo)) {
            validateRoomCapacity(newRoomNo);
        }

        existingStudent.setStudentName(dto.getStudentName().trim());
        existingStudent.setRoomNumber(newRoomNo);
        existingStudent.setAdmissionDate(dto.getAdmissionDate());
        existingStudent.setTotalFees(dto.getTotalFees());
        existingStudent.setFeesPaid(dto.getFeesPaid());
        existingStudent.setPendingFees(dto.getTotalFees() - dto.getFeesPaid());

        HostelStudent updatedStudent = hostelRepository.save(existingStudent);
        return convertToDTO(updatedStudent);
    }

    /**
     * Delete a student by their ID.
     */
    public void deleteStudent(Long id) {
        if (!hostelRepository.existsById(id)) {
            throw new ResourceNotFoundException("Cannot delete. Student not found with ID: " + id);
        }
        hostelRepository.deleteById(id);
    }

    /**
     * Report 1: Get students who have pending fees greater than 0.
     */
    public List<HostelStudentDTO> getStudentsWithPendingFees() {
        return hostelRepository.findByPendingFeesGreaterThan(0.0)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Additional Report: Get students who have fully paid (pending fees <= 0).
     */
    public List<HostelStudentDTO> getFullyPaidStudents() {
        return hostelRepository.findByPendingFeesLessThanEqual(0.0)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Report 2: Get all students staying in a specific room number.
     */
    public List<HostelStudentDTO> getStudentsByRoom(String roomNo) {
        if (roomNo == null || roomNo.trim().isEmpty()) {
            throw new IllegalArgumentException("Room number cannot be empty for room report.");
        }
        return hostelRepository.findByRoomNumber(roomNo.trim())
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Report 3: Get students admitted between start date and end date.
     */
    public List<HostelStudentDTO> getStudentsByAdmissionDateRange(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Both start date and end date must be provided.");
        }
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("Start date (" + start + ") must be before or equal to end date (" + end + ").");
        }
        return hostelRepository.findByAdmissionDateBetween(start, end)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // ==========================================
    // Helper Methods: Validation & Mapping
    // ==========================================

    private void validateRoomCapacity(String roomNo) {
        Optional<Room> roomOpt = roomRepository.findByRoomNumber(roomNo);
        if (roomOpt.isPresent()) {
            Room room = roomOpt.get();
            long occupied = hostelRepository.countByRoomNumber(roomNo);
            if (occupied >= room.getRoomCapacity()) {
                throw new IllegalArgumentException(
                        "Room " + roomNo + " is already at full capacity (" + occupied + "/" + room.getRoomCapacity() + " beds).");
            }
        }
    }

    private void validateStudentData(HostelStudentDTO dto) {
        if (dto.getStudentName() == null || dto.getStudentName().trim().isEmpty()) {
            throw new IllegalArgumentException("Student name cannot be empty.");
        }
        if (dto.getRoomNumber() == null || dto.getRoomNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("Room number cannot be empty.");
        }
        if (dto.getAdmissionDate() == null) {
            throw new IllegalArgumentException("Admission date must be a valid date.");
        }
        if (dto.getTotalFees() == null || dto.getTotalFees() < 0) {
            throw new IllegalArgumentException("Total fees cannot be negative.");
        }
        if (dto.getFeesPaid() == null || dto.getFeesPaid() < 0) {
            throw new IllegalArgumentException("Fees paid cannot be negative.");
        }
        if (dto.getFeesPaid() > dto.getTotalFees()) {
            throw new IllegalArgumentException("Fees paid (" + dto.getFeesPaid() +
                    ") cannot exceed total fees (" + dto.getTotalFees() + ").");
        }
    }

    public HostelStudentDTO convertToDTO(HostelStudent student) {
        return new HostelStudentDTO(
                student.getStudentId(),
                student.getStudentName(),
                student.getRoomNumber(),
                student.getAdmissionDate(),
                student.getTotalFees(),
                student.getFeesPaid(),
                student.getPendingFees()
        );
    }

    public HostelStudent convertToEntity(HostelStudentDTO dto) {
        HostelStudent student = new HostelStudent();
        student.setStudentId(dto.getStudentId());
        student.setStudentName(dto.getStudentName().trim());
        student.setRoomNumber(dto.getRoomNumber().trim());
        student.setAdmissionDate(dto.getAdmissionDate());
        student.setTotalFees(dto.getTotalFees());
        student.setFeesPaid(dto.getFeesPaid());
        student.setPendingFees(dto.getPendingFees());
        return student;
    }
}
