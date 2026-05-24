package com.postoffice.dto;

import com.postoffice.enums.Role;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponseDTO {
    private Long id;
    private String fullName;
    private String email;
    private Role role;
    private Long branchId;
    private String branchCity;
    private String message;
}
