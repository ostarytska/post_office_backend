package com.postoffice.repository;

import com.postoffice.entity.Payment;
import com.postoffice.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByParcelId(Long parcelId);
    Optional<Payment> findFirstByParcelIdOrderByPaymentDateDesc(Long parcelId);
    long countByPaymentStatus(PaymentStatus status);
}
