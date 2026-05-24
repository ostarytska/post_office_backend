package com.postoffice.repository;

import com.postoffice.entity.Parcel;
import com.postoffice.enums.ParcelStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ParcelRepository extends JpaRepository<Parcel, Long> {
    Optional<Parcel> findByTrackingNumber(String trackingNumber);
    
    long countByCurrentStatus(ParcelStatus status);
    
    @Query("SELECT COUNT(p) FROM Parcel p WHERE p.currentStatus = 'IN_TRANSIT'")
    long countInTransit();
    
    @Query("SELECT COUNT(p) FROM Parcel p WHERE p.currentStatus = 'ISSUED'")
    long countDelivered();
}
