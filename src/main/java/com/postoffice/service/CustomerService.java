package com.postoffice.service;

import com.postoffice.dto.CustomerCreateDTO;
import com.postoffice.dto.CustomerDTO;
import com.postoffice.entity.Customer;
import com.postoffice.exception.ResourceNotFoundException;
import com.postoffice.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    public List<CustomerDTO> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public CustomerDTO getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
        return toDTO(customer);
    }

    @Transactional
    public CustomerDTO createCustomer(CustomerCreateDTO dto) {
        Customer customer = Customer.builder()
                .fullName(dto.getFullName())
                .phone(dto.getPhone())
                .email(dto.getEmail())
                .city(dto.getCity())
                .address(dto.getAddress())
                .build();
        customer = customerRepository.save(customer);
        return toDTO(customer);
    }

    @Transactional
    public CustomerDTO updateCustomer(Long id, CustomerCreateDTO dto) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));

        customer.setFullName(dto.getFullName());
        customer.setPhone(dto.getPhone());
        customer.setEmail(dto.getEmail());
        customer.setCity(dto.getCity());
        customer.setAddress(dto.getAddress());

        customer = customerRepository.save(customer);
        return toDTO(customer);
    }

    @Transactional
    public void deleteCustomer(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Customer", id);
        }
        customerRepository.deleteById(id);
    }

    public Customer findEntityById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    private CustomerDTO toDTO(Customer customer) {
        return CustomerDTO.builder()
                .id(customer.getId())
                .fullName(customer.getFullName())
                .phone(customer.getPhone())
                .email(customer.getEmail())
                .city(customer.getCity())
                .address(customer.getAddress())
                .build();
    }
}
