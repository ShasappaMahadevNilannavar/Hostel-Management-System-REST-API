package com.hostel.management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

/**
 * FeePaymentDTO
 *
 * Used for recording and listing fee payment transactions.
 */
public class FeePaymentDTO {

    private Long paymentId;

    @NotNull(message = "Student ID is required.")
    private Long studentId;

    // Populated in responses for display
    private String studentName;
    private String roomNumber;

    @NotNull(message = "Payment amount is required.")
    @Positive(message = "Payment amount must be greater than zero.")
    private Double amountPaid;

    @NotNull(message = "Payment date is required.")
    private LocalDate paymentDate;

    @NotBlank(message = "Payment method is required.")
    private String paymentMethod;

    private String remarks;

    public FeePaymentDTO() {
    }

    public FeePaymentDTO(Long paymentId, Long studentId, String studentName, String roomNumber,
                         Double amountPaid, LocalDate paymentDate, String paymentMethod, String remarks) {
        this.paymentId = paymentId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.roomNumber = roomNumber;
        this.amountPaid = amountPaid;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
        this.remarks = remarks;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Long paymentId) {
        this.paymentId = paymentId;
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

    public Double getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(Double amountPaid) {
        this.amountPaid = amountPaid;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
