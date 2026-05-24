package com.postoffice.dto;

import com.postoffice.enums.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParcelDTO {
    private Long id;
    private String trackingNumber;
    
    // Sender info
    private Long senderId;
    private String senderFullName;
    private String senderPhone;
    private String senderCity;
    private String senderAddress;
    
    // Receiver info
    private Long receiverId;
    private String receiverFullName;
    private String receiverPhone;
    private String receiverCity;
    private String receiverAddress;
    
    // Branch info
    private Long senderBranchId;
    private String senderBranchCity;
    private String senderBranchAddress;
    
    private Long destinationBranchId;
    private String destinationBranchCity;
    private String destinationBranchAddress;
    
    private Long currentBranchId;
    private String currentBranchCity;
    private String currentBranchAddress;
    
    // Parcel details
    private ParcelType parcelType;
    private DeliveryType deliveryType;
    private PayerType payerType;
    private PaymentMethod paymentMethod;
    private Double weight;
    private BigDecimal declaredValue;
    private BigDecimal deliveryPrice;
    private Boolean fragile;
    private ParcelStatus currentStatus;
    private LocalDateTime createdAt;
    private LocalDateTime issuedAt;
    
    // Payment status
    private PaymentStatus paymentStatus;
}
