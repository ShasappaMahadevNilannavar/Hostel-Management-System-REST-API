package com.hostel.management.service;

import com.hostel.management.dto.FeePaymentDTO;
import com.hostel.management.exception.ResourceNotFoundException;
import com.hostel.management.model.FeePayment;
import com.hostel.management.model.HostelStudent;
import com.hostel.management.repository.FeePaymentRepository;
import com.hostel.management.repository.HostelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * FeePaymentService Class
 *
 * Handles recording genuine fee payment transactions and updating
 * the student's feesPaid and pendingFees atomically.
 */
@Service
public class FeePaymentService {

    private final FeePaymentRepository feePaymentRepository;
    private final HostelRepository hostelRepository;

    @Autowired
    public FeePaymentService(FeePaymentRepository feePaymentRepository, HostelRepository hostelRepository) {
        this.feePaymentRepository = feePaymentRepository;
        this.hostelRepository = hostelRepository;
    }

    /**
     * Retrieve all fee payment transactions, newest first.
     */
    public List<FeePaymentDTO> getAllPayments() {
        return feePaymentRepository.findAllByOrderByPaymentDateDescPaymentIdDesc()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retrieve payment history for a specific student.
     */
    public List<FeePaymentDTO> getPaymentsByStudentId(Long studentId) {
        if (!hostelRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found with ID: " + studentId);
        }
        return feePaymentRepository.findByStudentStudentIdOrderByPaymentDateDescPaymentIdDesc(studentId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Record a new fee payment for a student and update their balance.
     */
    @Transactional
    public FeePaymentDTO recordPayment(FeePaymentDTO dto) {
        HostelStudent student = hostelRepository.findById(dto.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + dto.getStudentId()));

        if (dto.getAmountPaid() == null || dto.getAmountPaid() <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }

        double currentPending = student.getPendingFees();
        if (currentPending <= 0) {
            throw new IllegalArgumentException("Student " + student.getStudentName() + " has no pending fees.");
        }

        if (dto.getAmountPaid() > currentPending) {
            throw new IllegalArgumentException("Payment amount (₹" + dto.getAmountPaid() +
                    ") exceeds pending fees (₹" + currentPending + ").");
        }

        // Update student's fee totals
        double newFeesPaid = student.getFeesPaid() + dto.getAmountPaid();
        double newPending = student.getTotalFees() - newFeesPaid;
        student.setFeesPaid(newFeesPaid);
        student.setPendingFees(Math.max(0.0, newPending));
        hostelRepository.save(student);

        // Save genuine payment transaction
        FeePayment payment = new FeePayment();
        payment.setStudent(student);
        payment.setAmountPaid(dto.getAmountPaid());
        payment.setPaymentDate(dto.getPaymentDate() != null ? dto.getPaymentDate() : LocalDate.now());
        payment.setPaymentMethod(dto.getPaymentMethod().trim());
        payment.setRemarks(dto.getRemarks() != null ? dto.getRemarks().trim() : "");

        FeePayment savedPayment = feePaymentRepository.save(payment);
        return convertToDTO(savedPayment);
    }

    private FeePaymentDTO convertToDTO(FeePayment payment) {
        HostelStudent student = payment.getStudent();
        return new FeePaymentDTO(
                payment.getPaymentId(),
                student.getStudentId(),
                student.getStudentName(),
                student.getRoomNumber(),
                payment.getAmountPaid(),
                payment.getPaymentDate(),
                payment.getPaymentMethod(),
                payment.getRemarks()
        );
    }
}
