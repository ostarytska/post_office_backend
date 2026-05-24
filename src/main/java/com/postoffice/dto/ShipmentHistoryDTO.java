package com.postoffice.dto;

import com.postoffice.enums.ParcelStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShipmentHistoryDTO {
    private Long id;
    private Long parcelId;
    private String parcelTrackingNumber;
    private ParcelStatus status;
    private LocalDateTime changedAt;
    private Long employeeId;
    private String employeeName;
    private Long branchId;
    private String branchCity;
    private String branchAddress;
    private String note;
}
