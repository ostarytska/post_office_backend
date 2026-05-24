package com.postoffice.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatsDTO {
    private Long totalParcels;
    private Long inTransitParcels;
    private Long deliveredParcels;
    private Long unpaidParcels;
    private Long totalEmployees;
    private Long totalBranches;
}
