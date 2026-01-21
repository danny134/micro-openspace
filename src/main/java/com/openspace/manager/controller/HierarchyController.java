package com.openspace.manager.controller;

import com.openspace.manager.dto.*;
import com.openspace.manager.service.HierarchyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class HierarchyController {

    private final HierarchyService hierarchyService;

    // --- Companies ---
    @PostMapping("/companies")
    public ResponseEntity<CompanyResponse> createCompany(@RequestBody CompanyRequest request) {
        return ResponseEntity.ok(hierarchyService.createCompany(request));
    }

    @PostMapping("/companies/setup")
    public ResponseEntity<CompanyResponse> setupCompany(@RequestBody CompanyRequest request, java.security.Principal principal) {
        return ResponseEntity.ok(hierarchyService.setupCompany(request, principal.getName()));
    }

    @GetMapping("/companies")
    public ResponseEntity<List<CompanyResponse>> getAllCompanies() {
        return ResponseEntity.ok(hierarchyService.getAllCompanies());
    }

    @GetMapping("/companies/{id}")
    public ResponseEntity<CompanyResponse> getCompanyById(@PathVariable Long id) {
        return ResponseEntity.ok(hierarchyService.getCompanyById(id));
    }

    @PutMapping("/companies/{id}")
    public ResponseEntity<CompanyResponse> updateCompany(@PathVariable Long id, @RequestBody CompanyRequest request) {
        return ResponseEntity.ok(hierarchyService.updateCompany(id, request));
    }

    @DeleteMapping("/companies/{id}")
    public ResponseEntity<Void> deleteCompany(@PathVariable Long id) {
        hierarchyService.deleteCompany(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/companies/me")
    public ResponseEntity<CompanyResponse> getMyCompany(java.security.Principal principal) {
        return ResponseEntity.ok(hierarchyService.getMyCompany(principal.getName()));
    }

    // --- Offices ---
    @PostMapping("/offices")
    public ResponseEntity<OfficeResponse> createOffice(@RequestBody OfficeRequest request) {
        return ResponseEntity.ok(hierarchyService.createOffice(request));
    }

    @GetMapping("/companies/{companyId}/offices")
    public ResponseEntity<List<OfficeResponse>> getOfficesByCompany(@PathVariable Long companyId) {
        return ResponseEntity.ok(hierarchyService.getOfficesByCompany(companyId));
    }

    // --- Floors ---
    @PostMapping("/floors")
    public ResponseEntity<FloorResponse> createFloor(@RequestBody FloorRequest request) {
        return ResponseEntity.ok(hierarchyService.createFloor(request));
    }

    @GetMapping("/offices/{officeId}/floors")
    public ResponseEntity<List<FloorResponse>> getFloorsByOffice(@PathVariable Long officeId) {
        return ResponseEntity.ok(hierarchyService.getFloorsByOffice(officeId));
    }

    @GetMapping("/floors/{floorId}")
    public ResponseEntity<FloorResponse> getFloorById(@PathVariable Long floorId) {
        return ResponseEntity.ok(hierarchyService.getFloorById(floorId));
    }
}
