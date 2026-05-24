package com.postoffice.controller;

import com.postoffice.dto.LoginRequestDTO;
import com.postoffice.dto.LoginResponseDTO;
import com.postoffice.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final EmployeeService employeeService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        LoginResponseDTO response = employeeService.login(request);
        return ResponseEntity.ok(response);
    }
}
