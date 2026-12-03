package com.hostel.management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDate;

/**
 * HostelStudentDTO (Data Transfer Object)
 *
 * Used for receiving input from client requests (HTML forms / REST API)
 * and sending validated responses back.
 */
public class HostelStudentDTO {

    private Long studentId;

    @NotBlank(message = "Student name cannot be empty.")
    private String studentName;

    @NotBlank(message = "Room number cannot be empty.")
    private String roomNumber;

    @NotNull(message = "Admission date must be valid and cannot be empty.")
    private LocalDate admissionDate;

    @NotNull(message = "Total fees is required.")
    @PositiveOrZero(message = "Total fees cannot be negative.")
    private Double totalFees;

    @NotNull(message = "Fees paid is required.")
    @PositiveOrZero(message = "Fees paid cannot be negative.")
    private Double feesPaid;

    // Pending fees is calculated automatically: (totalFees - feesPaid)
    private Double pendingFees;

    // Payment status derived automatically: PAID, PARTIALLY PAID, or PENDING
    private String paymentStatus;

    public HostelStudentDTO() {
    }

    public HostelStudentDTO(Long studentId, String studentName, String roomNumber,
                            LocalDate admissionDate, Double totalFees, Double feesPaid, Double pendingFees) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.roomNumber = roomNumber;
        this.admissionDate = admissionDate;
        this.totalFees = totalFees;
        this.feesPaid = feesPaid;
        this.pendingFees = pendingFees;
        this.paymentStatus = computePaymentStatus(totalFees, feesPaid, pendingFees);
    }

    public static String computePaymentStatus(Double totalFees, Double feesPaid, Double pendingFees) {
        if (pendingFees != null && pendingFees <= 0.0) {
            return "PAID";
        }
        if (feesPaid != null && feesPaid > 0.0) {
            return "PARTIALLY PAID";
        }
        return "PENDING";
    }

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

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
}
