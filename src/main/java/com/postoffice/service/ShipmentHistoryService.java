package com.postoffice.service;

import com.postoffice.dto.ShipmentHistoryDTO;
import com.postoffice.entity.Branch;
import com.postoffice.entity.Employee;
import com.postoffice.entity.Parcel;
import com.postoffice.entity.ShipmentHistory;
import com.postoffice.enums.ParcelStatus;
import com.postoffice.repository.ShipmentHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShipmentHistoryService {

    private final ShipmentHistoryRepository shipmentHistoryRepository;

    public List<ShipmentHistoryDTO> getHistoryByParcelId(Long parcelId) {
        return shipmentHistoryRepository.findByParcelIdOrderByChangedAtDesc(parcelId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void createHistoryEntry(Parcel parcel, ParcelStatus status, Employee employee, Branch branch, String note) {
        ShipmentHistory history = ShipmentHistory.builder()
                .parcel(parcel)
                .status(status)
                .employee(employee)
                .branch(branch)
                .note(note)
                .build();
        shipmentHistoryRepository.save(history);
    }

    private ShipmentHistoryDTO toDTO(ShipmentHistory history) {
        return ShipmentHistoryDTO.builder()
                .id(history.getId())
                .parcelId(history.getParcel().getId())
                .parcelTrackingNumber(history.getParcel().getTrackingNumber())
                .status(history.getStatus())
                .changedAt(history.getChangedAt())
                .employeeId(history.getEmployee() != null ? history.getEmployee().getId() : null)
                .employeeName(history.getEmployee() != null ? history.getEmployee().getFullName() : null)
                .branchId(history.getBranch() != null ? history.getBranch().getId() : null)
                .branchCity(history.getBranch() != null ? history.getBranch().getCity() : null)
                .branchAddress(history.getBranch() != null ? history.getBranch().getAddress() : null)
                .note(history.getNote())
                .build();
    }
}
