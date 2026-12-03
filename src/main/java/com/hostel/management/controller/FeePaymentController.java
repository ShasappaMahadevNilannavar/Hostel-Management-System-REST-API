package com.hostel.management.controller;

import com.hostel.management.dto.FeePaymentDTO;
import com.hostel.management.service.FeePaymentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * FeePaymentController Class
 *
 * REST Controller for recording genuine fee payments and viewing payment history.
 * Base URL: /api/v1/fee-payments
 */
@RestController
@RequestMapping("/api/v1/fee-payments")
@CrossOrigin(origins = "*")
public class FeePaymentController {

    private final FeePaymentService feePaymentService;

    @Autowired
    public FeePaymentController(FeePaymentService feePaymentService) {
        this.feePaymentService = feePaymentService;
    }

    @GetMapping
    public ResponseEntity<List<FeePaymentDTO>> getAllPayments() {
        return ResponseEntity.ok(feePaymentService.getAllPayments());
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<FeePaymentDTO>> getPaymentsByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(feePaymentService.getPaymentsByStudentId(studentId));
    }

    @PostMapping
    public ResponseEntity<FeePaymentDTO> recordPayment(@Valid @RequestBody FeePaymentDTO dto) {
        return new ResponseEntity<>(feePaymentService.recordPayment(dto), HttpStatus.CREATED);
    }
}
