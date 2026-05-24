package com.postoffice.dto;

import com.postoffice.enums.Role;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeDTO {
    private Long id;
    private String fullName;
    private String email;
    private Role role;
    private Long branchId;
    private String branchCity;
    private String branchAddress;
    private Boolean active;
    private LocalDateTime createdAt;
}
