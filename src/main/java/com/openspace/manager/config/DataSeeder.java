package com.openspace.manager.config;

import com.openspace.manager.model.Desk;
import com.openspace.manager.repository.DeskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final DeskRepository deskRepository;
    private final com.openspace.manager.repository.UserRepository userRepository;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
    private final com.openspace.manager.repository.CompanyRepository companyRepository;
    private final com.openspace.manager.repository.OfficeRepository officeRepository;
    private final com.openspace.manager.repository.FloorRepository floorRepository;

    @Override
    public void run(String... args) throws Exception {
        if (companyRepository.count() == 0) {

            // Create Company
            var company = com.openspace.manager.model.Company.builder().name("OpenSpace Corp").build();
            companyRepository.save(company);
            
            // Create Office
            var office = com.openspace.manager.model.Office.builder()
                    .name("Headquarters")
                    .address("123 Tech Street")
                    .company(company)
                    .build();
            officeRepository.save(office);

            // Create Floor
            var floor = com.openspace.manager.model.Floor.builder()
                    .name("Main Floor")
                    .levelNumber(1)
                    .office(office)
                    .build();
            floorRepository.save(floor);

            System.out.println("Seeding initial desks...");
            
            deskRepository.save(Desk.builder().code("A1").isActive(true).posX(10.0).posY(10.0).floor(floor).build());
            deskRepository.save(Desk.builder().code("B1").isActive(true).posX(20.0).posY(10.0).floor(floor).build());
            
            System.out.println("Desks 'A1' and 'B1' created on 'Main Floor'!");
            //Create admin
            userRepository.save(com.openspace.manager.model.User.builder()
                    .email("admin@openspace.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(com.openspace.manager.model.User.Role.ADMIN)
                    .company(company)
                    .build());

            // Create User
            userRepository.save(com.openspace.manager.model.User.builder()
                    .email("user@openspace.com")
                    .password(passwordEncoder.encode("user123"))
                    .role(com.openspace.manager.model.User.Role.USER)
                    .company(company)
                    .build());

            System.out.println("Users created and linked to 'OpenSpace Corp'!");
        }
    }
}
