package com.postoffice.controller;

import com.postoffice.dto.PaymentCreateDTO;
import com.postoffice.dto.PaymentDTO;
import com.postoffice.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping
    public ResponseEntity<List<PaymentDTO>> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    @GetMapping("/parcel/{parcelId}")
    public ResponseEntity<List<PaymentDTO>> getPaymentsByParcelId(@PathVariable Long parcelId) {
        return ResponseEntity.ok(paymentService.getPaymentsByParcelId(parcelId));
    }

    @PostMapping
    public ResponseEntity<PaymentDTO> createPayment(@Valid @RequestBody PaymentCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.createPayment(dto));
    }
}
