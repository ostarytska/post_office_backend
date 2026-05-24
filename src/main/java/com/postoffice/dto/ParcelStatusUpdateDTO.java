package com.postoffice.dto;

import com.postoffice.enums.ParcelStatus;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParcelStatusUpdateDTO {
    @NotNull(message = "New status is required")
    private ParcelStatus newStatus;
    
    private Long employeeId;
    private Long branchId;
    private String note;
}
