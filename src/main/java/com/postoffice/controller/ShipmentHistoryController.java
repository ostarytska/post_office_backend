package com.postoffice.controller;

import com.postoffice.dto.ShipmentHistoryDTO;
import com.postoffice.service.ShipmentHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shipment-history")
@RequiredArgsConstructor
public class ShipmentHistoryController {

    private final ShipmentHistoryService shipmentHistoryService;

    @GetMapping("/parcel/{parcelId}")
    public ResponseEntity<List<ShipmentHistoryDTO>> getHistoryByParcelId(@PathVariable Long parcelId) {
        return ResponseEntity.ok(shipmentHistoryService.getHistoryByParcelId(parcelId));
    }
}
