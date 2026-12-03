package com.hostel.management.model;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * FeePayment Entity Class
 *
 * Represents the "fee_payments" table in MySQL.
 * Records actual fee payment transactions linked to a HostelStudent.
 */
@Entity
@Table(name = "fee_payments")
public class FeePayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Long paymentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private HostelStudent student;

    @Column(name = "amount_paid", nullable = false)
    private Double amountPaid;

    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;

    @Column(name = "payment_method", nullable = false, length = 30)
    private String paymentMethod; // Cash, UPI, Card, Bank Transfer

    @Column(name = "remarks", length = 255)
    private String remarks;

    public FeePayment() {
    }

    public FeePayment(Long paymentId, HostelStudent student, Double amountPaid, LocalDate paymentDate, String paymentMethod, String remarks) {
        this.paymentId = paymentId;
        this.student = student;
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

    public HostelStudent getStudent() {
        return student;
    }

    public void setStudent(HostelStudent student) {
        this.student = student;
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
