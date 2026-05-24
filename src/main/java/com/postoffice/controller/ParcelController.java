package com.postoffice.controller;

import com.postoffice.dto.ParcelCreateDTO;
import com.postoffice.dto.ParcelDTO;
import com.postoffice.dto.ParcelStatusUpdateDTO;
import com.postoffice.service.ParcelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parcels")
@RequiredArgsConstructor
public class ParcelController {

    private final ParcelService parcelService;

    @GetMapping
    public ResponseEntity<List<ParcelDTO>> getAllParcels() {
        return ResponseEntity.ok(parcelService.getAllParcels());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ParcelDTO> getParcelById(@PathVariable Long id) {
        return ResponseEntity.ok(parcelService.getParcelById(id));
    }

    @GetMapping("/track/{trackingNumber}")
    public ResponseEntity<ParcelDTO> getParcelByTrackingNumber(@PathVariable String trackingNumber) {
        return ResponseEntity.ok(parcelService.getParcelByTrackingNumber(trackingNumber));
    }

    @PostMapping
    public ResponseEntity<ParcelDTO> createParcel(@Valid @RequestBody ParcelCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(parcelService.createParcel(dto));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ParcelDTO> updateParcelStatus(@PathVariable Long id, @Valid @RequestBody ParcelStatusUpdateDTO dto) {
        return ResponseEntity.ok(parcelService.updateParcelStatus(id, dto));
    }

    @PatchMapping("/{id}/issue")
    public ResponseEntity<ParcelDTO> issueParcel(@PathVariable Long id, @RequestParam(required = false) Long employeeId) {
        return ResponseEntity.ok(parcelService.issueParcel(id, employeeId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteParcel(@PathVariable Long id) {
        parcelService.deleteParcel(id);
        return ResponseEntity.noContent().build();
    }
}
