package com.openspace.manager.service;

import com.openspace.manager.dto.*;
import com.openspace.manager.model.Company;
import com.openspace.manager.model.Floor;
import com.openspace.manager.model.Office;
import com.openspace.manager.repository.CompanyRepository;
import com.openspace.manager.repository.FloorRepository;
import com.openspace.manager.repository.OfficeRepository;
import com.openspace.manager.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HierarchyService {

    private final CompanyRepository companyRepository;
    private final OfficeRepository officeRepository;
    private final FloorRepository floorRepository;
    private final UserRepository userRepository;

    // --- Company ---
    public CompanyResponse createCompany(CompanyRequest request) {
        Company company = Company.builder().name(request.name()).build();
        Company saved = companyRepository.save(company);
        return new CompanyResponse(saved.getId(), saved.getName());
    }

    public CompanyResponse setupCompany(CompanyRequest request, String userEmail) {
        Company company = Company.builder().name(request.name()).build();
        Company saved = companyRepository.save(company);
        
        userRepository.findByEmail(userEmail).ifPresent(user -> {
            user.setCompany(saved);
            userRepository.save(user);
        });
        
        return new CompanyResponse(saved.getId(), saved.getName());
    }

    public CompanyResponse getCompanyById(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Company not found"));
        return new CompanyResponse(company.getId(), company.getName());
    }

    public List<CompanyResponse> getAllCompanies() {
        return companyRepository.findAll().stream()
                .map(c -> new CompanyResponse(c.getId(), c.getName()))
                .toList();
    }

    public CompanyResponse updateCompany(Long id, CompanyRequest request) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Company not found"));
        company.setName(request.name());
        Company saved = companyRepository.save(company);
        return new CompanyResponse(saved.getId(), saved.getName());
    }

    public void deleteCompany(Long id) {
        if (!companyRepository.existsById(id)) {
            throw new EntityNotFoundException("Company not found");
        }
        companyRepository.deleteById(id);
    }

    public CompanyResponse getMyCompany(String userEmail) {
        com.openspace.manager.model.User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        
        if (user.getCompany() == null) {
            throw new EntityNotFoundException("User has no company associated");
        }
        
        return new CompanyResponse(user.getCompany().getId(), user.getCompany().getName());
    }
    
    // --- Office ---
    public OfficeResponse createOffice(OfficeRequest request) {
        Company company = companyRepository.findById(request.companyId())
                .orElseThrow(() -> new EntityNotFoundException("Company not found"));
        
        Office office = Office.builder()
                .name(request.name())
                .address(request.address())
                .company(company)
                .build();
        
        Office saved = officeRepository.save(office);
        return new OfficeResponse(saved.getId(), saved.getName(), saved.getAddress(), saved.getCompany().getId());
    }

    public List<OfficeResponse> getOfficesByCompany(Long companyId) {
        return officeRepository.findByCompanyId(companyId).stream()
                .map(o -> new OfficeResponse(o.getId(), o.getName(), o.getAddress(), o.getCompany().getId()))
                .toList();
    }

    // --- Floor ---
    public FloorResponse createFloor(FloorRequest request) {
        Office office = officeRepository.findById(request.officeId())
                .orElseThrow(() -> new EntityNotFoundException("Office not found"));
        
        Floor floor = Floor.builder()
                .name(request.name())
                .levelNumber(request.levelNumber())
                .mapImageUrl(request.mapImageUrl())
                .office(office)
                .build();
        
        Floor saved = floorRepository.save(floor);
        return new FloorResponse(saved.getId(), saved.getName(), saved.getLevelNumber(), saved.getMapImageUrl(), saved.getOffice().getId());
    }

    public FloorResponse getFloorById(Long floorId) {
        Floor floor = floorRepository.findById(floorId)
                .orElseThrow(() -> new EntityNotFoundException("Floor not found"));
        return new FloorResponse(floor.getId(), floor.getName(), floor.getLevelNumber(), floor.getMapImageUrl(), floor.getOffice().getId());
    }

    public List<FloorResponse> getFloorsByOffice(Long officeId) {
        return floorRepository.findByOfficeId(officeId).stream()
                .map(f -> new FloorResponse(f.getId(), f.getName(), f.getLevelNumber(), f.getMapImageUrl(), f.getOffice().getId()))
                .toList();
    }
}
