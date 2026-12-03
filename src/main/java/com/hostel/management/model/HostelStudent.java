package com.hostel.management.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * HostelStudent Entity Class
 * 
 * Represents the "hostel_students" table in the MySQL database.
 * Each instance of this class corresponds to one student row in the table.
 */
@Entity
@Table(name = "hostel_students")
public class HostelStudent {

    // 1. StudentID - Automatically generated unique primary key
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "student_id")
    private Long studentId;

    // 2. StudentName - Full name of the student
    @Column(name = "student_name", nullable = false, length = 100)
    private String studentName;

    // 3. RoomNumber - Assigned room number in the hostel
    @Column(name = "room_number", nullable = false, length = 20)
    private String roomNumber;

    // 4. AdmissionDate - Date when the student joined the hostel
    @Column(name = "admission_date", nullable = false)
    private LocalDate admissionDate;

    // 5. TotalFees - Total hostel fee charged
    @Column(name = "total_fees", nullable = false)
    private Double totalFees;

    // 6. FeesPaid - Fee amount paid so far
    @Column(name = "fees_paid", nullable = false)
    private Double feesPaid;

    // 7. PendingFees - Remaining balance fee (TotalFees - FeesPaid)
    @Column(name = "pending_fees", nullable = false)
    private Double pendingFees;

    // Associated fee payment transactions (cascade delete if student is removed)
    @JsonIgnore
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FeePayment> feePayments = new ArrayList<>();

    // Default No-Arg Constructor (Required by JPA/Hibernate)
    public HostelStudent() {
    }

    // Parameterized Constructor (Convenient for creating instances)
    public HostelStudent(Long studentId, String studentName, String roomNumber, 
                         LocalDate admissionDate, Double totalFees, Double feesPaid, Double pendingFees) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.roomNumber = roomNumber;
        this.admissionDate = admissionDate;
        this.totalFees = totalFees;
        this.feesPaid = feesPaid;
        this.pendingFees = pendingFees;
    }

    // --- Getters and Setters ---

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public LocalDate getAdmissionDate() {
        return admissionDate;
    }

    public void setAdmissionDate(LocalDate admissionDate) {
        this.admissionDate = admissionDate;
    }

    public Double getTotalFees() {
        return totalFees;
    }

    public void setTotalFees(Double totalFees) {
        this.totalFees = totalFees;
    }

    public Double getFeesPaid() {
        return feesPaid;
    }

    public void setFeesPaid(Double feesPaid) {
        this.feesPaid = feesPaid;
    }

    public Double getPendingFees() {
        return pendingFees;
    }

    public void setPendingFees(Double pendingFees) {
        this.pendingFees = pendingFees;
    }

    @Override
    public String toString() {
        return "HostelStudent{" +
                "studentId=" + studentId +
                ", studentName='" + studentName + '\'' +
                ", roomNumber='" + roomNumber + '\'' +
                ", admissionDate=" + admissionDate +
                ", totalFees=" + totalFees +
                ", feesPaid=" + feesPaid +
                ", pendingFees=" + pendingFees +
                '}';
    }
}
