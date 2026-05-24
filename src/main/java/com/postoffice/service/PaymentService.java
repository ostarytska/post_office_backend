package com.postoffice.service;

import com.postoffice.dto.PaymentCreateDTO;
import com.postoffice.dto.PaymentDTO;
import com.postoffice.entity.Parcel;
import com.postoffice.entity.Payment;
import com.postoffice.enums.PaymentStatus;
import com.postoffice.exception.ResourceNotFoundException;
import com.postoffice.repository.ParcelRepository;
import com.postoffice.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final ParcelRepository parcelRepository;

    public List<PaymentDTO> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<PaymentDTO> getPaymentsByParcelId(Long parcelId) {
        return paymentRepository.findByParcelId(parcelId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public PaymentDTO createPayment(PaymentCreateDTO dto) {
        Parcel parcel = parcelRepository.findById(dto.getParcelId())
                .orElseThrow(() -> new ResourceNotFoundException("Parcel", dto.getParcelId()));

        Payment payment = Payment.builder()
                .parcel(parcel)
                .amount(dto.getAmount())
                .paymentMethod(dto.getPaymentMethod())
                .paymentStatus(PaymentStatus.PAID)
                .build();

        payment = paymentRepository.save(payment);
        return toDTO(payment);
    }

    public long countUnpaid() {
        return paymentRepository.countByPaymentStatus(PaymentStatus.UNPAID);
    }

    private PaymentDTO toDTO(Payment payment) {
        return PaymentDTO.builder()
                .id(payment.getId())
                .parcelId(payment.getParcel().getId())
                .parcelTrackingNumber(payment.getParcel().getTrackingNumber())
                .amount(payment.getAmount())
                .paymentMethod(payment.getPaymentMethod())
                .paymentStatus(payment.getPaymentStatus())
                .paymentDate(payment.getPaymentDate())
                .build();
    }
}
