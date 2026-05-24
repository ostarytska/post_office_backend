package com.postoffice.service;

import com.postoffice.dto.DashboardStatsDTO;
import com.postoffice.enums.ParcelStatus;
import com.postoffice.enums.PaymentStatus;
import com.postoffice.repository.BranchRepository;
import com.postoffice.repository.EmployeeRepository;
import com.postoffice.repository.ParcelRepository;
import com.postoffice.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ParcelRepository parcelRepository;
    private final EmployeeRepository employeeRepository;
    private final BranchRepository branchRepository;
    private final PaymentRepository paymentRepository;

    public DashboardStatsDTO getStats() {
        long totalParcels = parcelRepository.count();
        long inTransitParcels = parcelRepository.countByCurrentStatus(ParcelStatus.IN_TRANSIT);
        long deliveredParcels = parcelRepository.countByCurrentStatus(ParcelStatus.ISSUED);
        long unpaidParcels = countUnpaidParcels();
        long totalEmployees = employeeRepository.count();
        long totalBranches = branchRepository.count();

        return DashboardStatsDTO.builder()
                .totalParcels(totalParcels)
                .inTransitParcels(inTransitParcels)
                .deliveredParcels(deliveredParcels)
                .unpaidParcels(unpaidParcels)
                .totalEmployees(totalEmployees)
                .totalBranches(totalBranches)
                .build();
    }

    private long countUnpaidParcels() {
        // Count parcels that don't have a PAID payment
        long totalParcels = parcelRepository.count();
        long paidParcels = paymentRepository.countByPaymentStatus(PaymentStatus.PAID);
        return totalParcels - paidParcels;
    }
}
