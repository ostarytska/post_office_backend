package com.postoffice.service;

import com.postoffice.dto.*;
import com.postoffice.entity.Branch;
import com.postoffice.entity.Employee;
import com.postoffice.exception.InvalidOperationException;
import com.postoffice.exception.ResourceNotFoundException;
import com.postoffice.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final BranchService branchService;

    public List<EmployeeDTO> getAllEmployees() {
        return employeeRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public EmployeeDTO getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
        return toDTO(employee);
    }

    @Transactional
    public EmployeeDTO createEmployee(EmployeeCreateDTO dto) {
        if (employeeRepository.existsByEmail(dto.getEmail())) {
            throw new InvalidOperationException("Employee with email " + dto.getEmail() + " already exists");
        }

        Branch branch = branchService.findEntityById(dto.getBranchId());

        Employee employee = Employee.builder()
                .fullName(dto.getFullName())
                .email(dto.getEmail())
                .password(dto.getPassword()) // In production, hash the password
                .role(dto.getRole())
                .branch(branch)
                .active(dto.getActive() != null ? dto.getActive() : true)
                .build();

        employee = employeeRepository.save(employee);
        return toDTO(employee);
    }

    @Transactional
    public EmployeeDTO updateEmployee(Long id, EmployeeUpdateDTO dto) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));

        if (dto.getFullName() != null) {
            employee.setFullName(dto.getFullName());
        }
        if (dto.getEmail() != null) {
            if (!employee.getEmail().equals(dto.getEmail()) && employeeRepository.existsByEmail(dto.getEmail())) {
                throw new InvalidOperationException("Employee with email " + dto.getEmail() + " already exists");
            }
            employee.setEmail(dto.getEmail());
        }
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            employee.setPassword(dto.getPassword()); // In production, hash the password
        }
        if (dto.getRole() != null) {
            employee.setRole(dto.getRole());
        }
        if (dto.getBranchId() != null) {
            Branch branch = branchService.findEntityById(dto.getBranchId());
            employee.setBranch(branch);
        }
        if (dto.getActive() != null) {
            employee.setActive(dto.getActive());
        }

        employee = employeeRepository.save(employee);
        return toDTO(employee);
    }

    @Transactional
    public void deleteEmployee(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employee", id);
        }
        employeeRepository.deleteById(id);
    }

    public LoginResponseDTO login(LoginRequestDTO dto) {
        Employee employee = employeeRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new InvalidOperationException("Invalid email or password"));

        if (!employee.getPassword().equals(dto.getPassword())) {
            throw new InvalidOperationException("Invalid email or password");
        }

        if (!employee.getActive()) {
            throw new InvalidOperationException("Employee account is deactivated");
        }

        return LoginResponseDTO.builder()
                .id(employee.getId())
                .fullName(employee.getFullName())
                .email(employee.getEmail())
                .role(employee.getRole())
                .branchId(employee.getBranch() != null ? employee.getBranch().getId() : null)
                .branchCity(employee.getBranch() != null ? employee.getBranch().getCity() : null)
                .message("Login successful")
                .build();
    }

    public Employee findEntityById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
    }

    public long count() {
        return employeeRepository.count();
    }

    private EmployeeDTO toDTO(Employee employee) {
        return EmployeeDTO.builder()
                .id(employee.getId())
                .fullName(employee.getFullName())
                .email(employee.getEmail())
                .role(employee.getRole())
                .branchId(employee.getBranch() != null ? employee.getBranch().getId() : null)
                .branchCity(employee.getBranch() != null ? employee.getBranch().getCity() : null)
                .branchAddress(employee.getBranch() != null ? employee.getBranch().getAddress() : null)
                .active(employee.getActive())
                .createdAt(employee.getCreatedAt())
                .build();
    }
}
