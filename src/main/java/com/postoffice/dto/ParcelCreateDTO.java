package com.postoffice.dto;

import com.postoffice.enums.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParcelCreateDTO {
    @NotNull(message = "Sender ID is required")
    private Long senderId;

    @NotNull(message = "Receiver ID is required")
    private Long receiverId;

    @NotNull(message = "Sender branch ID is required")
    private Long senderBranchId;

    @NotNull(message = "Destination branch ID is required")
    private Long destinationBranchId;

    @NotNull(message = "Parcel type is required")
    private ParcelType parcelType;

    @NotNull(message = "Delivery type is required")
    private DeliveryType deliveryType;

    @NotNull(message = "Payer type is required")
    private PayerType payerType;

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    @NotNull(message = "Weight is required")
    @Positive(message = "Weight must be positive")
    private Double weight;

    @NotNull(message = "Declared value is required")
    @Positive(message = "Declared value must be positive")
    private BigDecimal declaredValue;

    private Boolean fragile = false;
    
    // Optional: Employee ID who registers the parcel
    private Long employeeId;
}
