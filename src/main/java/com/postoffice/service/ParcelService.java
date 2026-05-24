package com.postoffice.service;

import com.postoffice.dto.ParcelCreateDTO;
import com.postoffice.dto.ParcelDTO;
import com.postoffice.dto.ParcelStatusUpdateDTO;
import com.postoffice.entity.*;
import com.postoffice.enums.ParcelStatus;
import com.postoffice.enums.PaymentStatus;
import com.postoffice.exception.InvalidOperationException;
import com.postoffice.exception.ResourceNotFoundException;
import com.postoffice.repository.ParcelRepository;
import com.postoffice.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ParcelService {

    private final ParcelRepository parcelRepository;
    private final PaymentRepository paymentRepository;
    private final CustomerService customerService;
    private final BranchService branchService;
    private final EmployeeService employeeService;
    private final ShipmentHistoryService shipmentHistoryService;

    public List<ParcelDTO> getAllParcels() {
        return parcelRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public ParcelDTO getParcelById(Long id) {
        Parcel parcel = parcelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parcel", id));
        return toDTO(parcel);
    }

    public ParcelDTO getParcelByTrackingNumber(String trackingNumber) {
        Parcel parcel = parcelRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Parcel", "trackingNumber", trackingNumber));
        return toDTO(parcel);
    }

    @Transactional
    public ParcelDTO createParcel(ParcelCreateDTO dto) {
        Customer sender = customerService.findEntityById(dto.getSenderId());
        Customer receiver = customerService.findEntityById(dto.getReceiverId());
        Branch senderBranch = branchService.findEntityById(dto.getSenderBranchId());
        Branch destinationBranch = branchService.findEntityById(dto.getDestinationBranchId());

        // Generate tracking number
        String trackingNumber = generateTrackingNumber();

        // Calculate delivery price
        BigDecimal deliveryPrice = calculateDeliveryPrice(dto);

        Parcel parcel = Parcel.builder()
                .trackingNumber(trackingNumber)
                .sender(sender)
                .receiver(receiver)
                .senderBranch(senderBranch)
                .destinationBranch(destinationBranch)
                .currentBranch(senderBranch) // Initially at sender branch
                .parcelType(dto.getParcelType())
                .deliveryType(dto.getDeliveryType())
                .payerType(dto.getPayerType())
                .paymentMethod(dto.getPaymentMethod())
                .weight(dto.getWeight())
                .declaredValue(dto.getDeclaredValue())
                .deliveryPrice(deliveryPrice)
                .fragile(dto.getFragile() != null ? dto.getFragile() : false)
                .currentStatus(ParcelStatus.ACCEPTED)
                .build();

        parcel = parcelRepository.save(parcel);

        // Create initial shipment history
        Employee employee = dto.getEmployeeId() != null ? employeeService.findEntityById(dto.getEmployeeId()) : null;
        shipmentHistoryService.createHistoryEntry(parcel, ParcelStatus.ACCEPTED, employee, senderBranch, "Посилка прийнята");

        return toDTO(parcel);
    }

    @Transactional
    public ParcelDTO updateParcelStatus(Long id, ParcelStatusUpdateDTO dto) {
        Parcel parcel = parcelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parcel", id));

        // Validate status transition
        validateStatusTransition(parcel.getCurrentStatus(), dto.getNewStatus());

        parcel.setCurrentStatus(dto.getNewStatus());

        // Update current branch if provided
        Branch branch = parcel.getCurrentBranch();
        if (dto.getBranchId() != null) {
            branch = branchService.findEntityById(dto.getBranchId());
            parcel.setCurrentBranch(branch);
        }

        parcel = parcelRepository.save(parcel);

        // Create shipment history entry
        Employee employee = dto.getEmployeeId() != null ? employeeService.findEntityById(dto.getEmployeeId()) : null;
        shipmentHistoryService.createHistoryEntry(parcel, dto.getNewStatus(), employee, branch, dto.getNote());

        return toDTO(parcel);
    }

    @Transactional
    public ParcelDTO issueParcel(Long id, Long employeeId) {
        Parcel parcel = parcelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parcel", id));

        // Check if status is READY_FOR_PICKUP
        if (parcel.getCurrentStatus() != ParcelStatus.READY_FOR_PICKUP) {
            throw new InvalidOperationException("Parcel can only be issued when status is READY_FOR_PICKUP. Current status: " + parcel.getCurrentStatus());
        }

        // Check if payment is PAID
        PaymentStatus paymentStatus = getPaymentStatus(parcel.getId());
        if (paymentStatus != PaymentStatus.PAID) {
            throw new InvalidOperationException("Parcel can only be issued when payment is PAID. Current payment status: " + paymentStatus);
        }

        parcel.setCurrentStatus(ParcelStatus.ISSUED);
        parcel.setIssuedAt(LocalDateTime.now());
        parcel = parcelRepository.save(parcel);

        // Create shipment history entry
        Employee employee = employeeId != null ? employeeService.findEntityById(employeeId) : null;
        shipmentHistoryService.createHistoryEntry(parcel, ParcelStatus.ISSUED, employee, parcel.getCurrentBranch(), "Посилка видана отримувачу");

        return toDTO(parcel);
    }

    @Transactional
    public void deleteParcel(Long id) {
        if (!parcelRepository.existsById(id)) {
            throw new ResourceNotFoundException("Parcel", id);
        }
        parcelRepository.deleteById(id);
    }

    public long count() {
        return parcelRepository.count();
    }

    public long countByStatus(ParcelStatus status) {
        return parcelRepository.countByCurrentStatus(status);
    }

    private String generateTrackingNumber() {
        // Format: PO + timestamp + random 4 chars
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return "PO" + System.currentTimeMillis() % 100000000 + uuid;
    }

    private BigDecimal calculateDeliveryPrice(ParcelCreateDTO dto) {
        BigDecimal basePrice = BigDecimal.ZERO;

        // Base price by parcel type
        switch (dto.getParcelType()) {
            case DOCUMENT -> basePrice = new BigDecimal("25.00");
            case SMALL -> basePrice = new BigDecimal("45.00");
            case MEDIUM -> basePrice = new BigDecimal("65.00");
            case LARGE -> basePrice = new BigDecimal("95.00");
        }

        // Multiplier by delivery type
        BigDecimal multiplier = BigDecimal.ONE;
        switch (dto.getDeliveryType()) {
            case STANDARD -> multiplier = new BigDecimal("1.0");
            case EXPRESS -> multiplier = new BigDecimal("1.5");
            case COURIER -> multiplier = new BigDecimal("2.0");
        }

        // Weight surcharge (per kg over 1kg)
        BigDecimal weightSurcharge = BigDecimal.ZERO;
        if (dto.getWeight() > 1.0) {
            weightSurcharge = new BigDecimal((dto.getWeight() - 1.0) * 10);
        }

        // Insurance based on declared value (1%)
        BigDecimal insurance = dto.getDeclaredValue().multiply(new BigDecimal("0.01"));

        // Fragile surcharge
        BigDecimal fragileSurcharge = (dto.getFragile() != null && dto.getFragile()) ? new BigDecimal("15.00") : BigDecimal.ZERO;

        return basePrice.multiply(multiplier)
                .add(weightSurcharge)
                .add(insurance)
                .add(fragileSurcharge)
                .setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    private void validateStatusTransition(ParcelStatus currentStatus, ParcelStatus newStatus) {
        // CANCELED can be set from any status
        if (newStatus == ParcelStatus.CANCELED) {
            return;
        }

        boolean valid = switch (currentStatus) {
            case ACCEPTED -> newStatus == ParcelStatus.IN_TRANSIT;
            case IN_TRANSIT -> newStatus == ParcelStatus.ARRIVED_AT_BRANCH;
            case ARRIVED_AT_BRANCH -> newStatus == ParcelStatus.READY_FOR_PICKUP || newStatus == ParcelStatus.IN_TRANSIT;
            case READY_FOR_PICKUP -> newStatus == ParcelStatus.ISSUED;
            case ISSUED, CANCELED -> false;
        };

        if (!valid) {
            throw new InvalidOperationException("Invalid status transition from " + currentStatus + " to " + newStatus);
        }
    }

    private PaymentStatus getPaymentStatus(Long parcelId) {
        return paymentRepository.findFirstByParcelIdOrderByPaymentDateDesc(parcelId)
                .map(Payment::getPaymentStatus)
                .orElse(PaymentStatus.UNPAID);
    }

    public Parcel findEntityById(Long id) {
        return parcelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parcel", id));
    }

    private ParcelDTO toDTO(Parcel parcel) {
        PaymentStatus paymentStatus = getPaymentStatus(parcel.getId());

        return ParcelDTO.builder()
                .id(parcel.getId())
                .trackingNumber(parcel.getTrackingNumber())
                // Sender
                .senderId(parcel.getSender().getId())
                .senderFullName(parcel.getSender().getFullName())
                .senderPhone(parcel.getSender().getPhone())
                .senderCity(parcel.getSender().getCity())
                .senderAddress(parcel.getSender().getAddress())
                // Receiver
                .receiverId(parcel.getReceiver().getId())
                .receiverFullName(parcel.getReceiver().getFullName())
                .receiverPhone(parcel.getReceiver().getPhone())
                .receiverCity(parcel.getReceiver().getCity())
                .receiverAddress(parcel.getReceiver().getAddress())
                // Branches
                .senderBranchId(parcel.getSenderBranch().getId())
                .senderBranchCity(parcel.getSenderBranch().getCity())
                .senderBranchAddress(parcel.getSenderBranch().getAddress())
                .destinationBranchId(parcel.getDestinationBranch().getId())
                .destinationBranchCity(parcel.getDestinationBranch().getCity())
                .destinationBranchAddress(parcel.getDestinationBranch().getAddress())
                .currentBranchId(parcel.getCurrentBranch().getId())
                .currentBranchCity(parcel.getCurrentBranch().getCity())
                .currentBranchAddress(parcel.getCurrentBranch().getAddress())
                // Details
                .parcelType(parcel.getParcelType())
                .deliveryType(parcel.getDeliveryType())
                .payerType(parcel.getPayerType())
                .paymentMethod(parcel.getPaymentMethod())
                .weight(parcel.getWeight())
                .declaredValue(parcel.getDeclaredValue())
                .deliveryPrice(parcel.getDeliveryPrice())
                .fragile(parcel.getFragile())
                .currentStatus(parcel.getCurrentStatus())
                .createdAt(parcel.getCreatedAt())
                .issuedAt(parcel.getIssuedAt())
                .paymentStatus(paymentStatus)
                .build();
    }
}
