package com.postoffice.dto;

import com.postoffice.enums.Role;
import jakarta.validation.constraints.Email;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeUpdateDTO {
    private String fullName;

    @Email(message = "Invalid email format")
    private String email;

    private String password;

    private Role role;

    private Long branchId;

    private Boolean active;
}
