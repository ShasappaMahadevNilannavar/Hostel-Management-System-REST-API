package com.hostel.management.controller;

import com.hostel.management.dto.HostelStudentDTO;
import com.hostel.management.service.HostelService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * HostelController Class
 * 
 * REST Controller exposing API endpoints for managing hostel students and generating reports.
 * Base URL: /api/v1/hostel-students
 */
@RestController
@RequestMapping("/api/v1/hostel-students")
@CrossOrigin(origins = "*") // Allows calls from frontend running on any host/port
public class HostelController {

    private final HostelService hostelService;

    @Autowired
    public HostelController(HostelService hostelService) {
        this.hostelService = hostelService;
    }

    /**
     * 1. GET /api/v1/hostel-students
     * Retrieve all hostel students.
     */
    @GetMapping
    public ResponseEntity<List<HostelStudentDTO>> getAllStudents() {
        List<HostelStudentDTO> students = hostelService.getAllStudents();
        return ResponseEntity.ok(students);
    }

    /**
     * 2. GET /api/v1/hostel-students/{id}
     * Retrieve a single student by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<HostelStudentDTO> getStudentById(@PathVariable Long id) {
        HostelStudentDTO student = hostelService.getStudentById(id);
        return ResponseEntity.ok(student);
    }

    /**
     * 3. POST /api/v1/hostel-students
     * Add a new student to the hostel system.
     */
    @PostMapping
    public ResponseEntity<HostelStudentDTO> addStudent(@Valid @RequestBody HostelStudentDTO dto) {
        HostelStudentDTO createdStudent = hostelService.addStudent(dto);
        return new ResponseEntity<>(createdStudent, HttpStatus.CREATED);
    }

    /**
     * 4. PUT /api/v1/hostel-students/{id}
     * Update an existing student's details.
     */
    @PutMapping("/{id}")
    public ResponseEntity<HostelStudentDTO> updateStudent(@PathVariable Long id, 
                                                          @Valid @RequestBody HostelStudentDTO dto) {
        HostelStudentDTO updatedStudent = hostelService.updateStudent(id, dto);
        return ResponseEntity.ok(updatedStudent);
    }

    /**
     * 5. DELETE /api/v1/hostel-students/{id}
     * Remove a student from the hostel system.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteStudent(@PathVariable Long id) {
        hostelService.deleteStudent(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Student with ID " + id + " has been successfully deleted.");
        return ResponseEntity.ok(response);
    }

    /**
     * 6. Report 1: GET /api/v1/hostel-students/reports/pending-fees
     * Display students who have pending fees greater than zero.
     */
    @GetMapping("/reports/pending-fees")
    public ResponseEntity<List<HostelStudentDTO>> getPendingFeesReport() {
        List<HostelStudentDTO> students = hostelService.getStudentsWithPendingFees();
        return ResponseEntity.ok(students);
    }

    /**
     * Additional Report: GET /api/v1/hostel-students/reports/paid
     * Display students who have fully paid their fees (pendingFees <= 0).
     */
    @GetMapping("/reports/paid")
    public ResponseEntity<List<HostelStudentDTO>> getFullyPaidReport() {
        List<HostelStudentDTO> students = hostelService.getFullyPaidStudents();
        return ResponseEntity.ok(students);
    }

    /**
     * 7. Report 2: GET /api/v1/hostel-students/reports/room?roomNo=101
     * Display all students staying in the given room number.
     */
    @GetMapping("/reports/room")
    public ResponseEntity<List<HostelStudentDTO>> getRoomOccupantsReport(
            @RequestParam("roomNo") String roomNo) {
        List<HostelStudentDTO> students = hostelService.getStudentsByRoom(roomNo);
        return ResponseEntity.ok(students);
    }

    /**
     * 8. Report 3: GET /api/v1/hostel-students/reports/admissions?start=2026-01-01&end=2026-12-31
     * Display students admitted between the specified start date and end date.
     */
    @GetMapping("/reports/admissions")
    public ResponseEntity<List<HostelStudentDTO>> getAdmissionsReport(
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        List<HostelStudentDTO> students = hostelService.getStudentsByAdmissionDateRange(start, end);
        return ResponseEntity.ok(students);
    }
}
