package com.hostel.management.repository;

import com.hostel.management.model.FeePayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * FeePaymentRepository Interface
 *
 * Provides database operations for student fee payment transactions.
 */
@Repository
public interface FeePaymentRepository extends JpaRepository<FeePayment, Long> {

    /**
     * Retrieve payment history for a specific student, newest first.
     */
    List<FeePayment> findByStudentStudentIdOrderByPaymentDateDescPaymentIdDesc(Long studentId);

    /**
     * Retrieve all payment transactions, newest first.
     */
    List<FeePayment> findAllByOrderByPaymentDateDescPaymentIdDesc();
}
