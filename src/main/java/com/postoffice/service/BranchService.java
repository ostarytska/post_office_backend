package com.postoffice.service;

import com.postoffice.dto.BranchCreateDTO;
import com.postoffice.dto.BranchDTO;
import com.postoffice.entity.Branch;
import com.postoffice.exception.ResourceNotFoundException;
import com.postoffice.repository.BranchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BranchService {

    private final BranchRepository branchRepository;

    public List<BranchDTO> getAllBranches() {
        return branchRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public BranchDTO getBranchById(Long id) {
        Branch branch = branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Branch", id));
        return toDTO(branch);
    }

    @Transactional
    public BranchDTO createBranch(BranchCreateDTO dto) {
        Branch branch = Branch.builder()
                .city(dto.getCity())
                .address(dto.getAddress())
                .phone(dto.getPhone())
                .build();
        branch = branchRepository.save(branch);
        return toDTO(branch);
    }

    @Transactional
    public BranchDTO updateBranch(Long id, BranchCreateDTO dto) {
        Branch branch = branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Branch", id));
        
        branch.setCity(dto.getCity());
        branch.setAddress(dto.getAddress());
        branch.setPhone(dto.getPhone());
        
        branch = branchRepository.save(branch);
        return toDTO(branch);
    }

    @Transactional
    public void deleteBranch(Long id) {
        if (!branchRepository.existsById(id)) {
            throw new ResourceNotFoundException("Branch", id);
        }
        branchRepository.deleteById(id);
    }

    public Branch findEntityById(Long id) {
        return branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Branch", id));
    }

    public long count() {
        return branchRepository.count();
    }

    private BranchDTO toDTO(Branch branch) {
        return BranchDTO.builder()
                .id(branch.getId())
                .city(branch.getCity())
                .address(branch.getAddress())
                .phone(branch.getPhone())
                .build();
    }
}
