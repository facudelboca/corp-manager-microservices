package com.corpmanager.organizationservice.loader;

import com.corpmanager.organizationservice.dto.DepartmentRequest;
import com.corpmanager.organizationservice.dto.DepartmentResponse;
import com.corpmanager.organizationservice.dto.EmployeeRequest;
import com.corpmanager.organizationservice.repository.DepartmentRepository;
import com.corpmanager.organizationservice.service.OrganizationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final OrganizationService organizationService;
    private final DepartmentRepository departmentRepository;

    @Override
    public void run(String... args) throws Exception {
        if (departmentRepository.count() == 0) {
            log.info("Loading initial Organization seed data...");
            
            DepartmentResponse it = organizationService.createDepartment(new DepartmentRequest("Engineering"));
            DepartmentResponse hr = organizationService.createDepartment(new DepartmentRequest("Human Resources"));
            DepartmentResponse mkt = organizationService.createDepartment(new DepartmentRequest("Marketing"));

            organizationService.createEmployee(EmployeeRequest.builder()
                    .name("Lucas Martinez")
                    .age(30)
                    .position("Lead Software Engineer")
                    .departmentId(it.getId())
                    .build());

            organizationService.createEmployee(EmployeeRequest.builder()
                    .name("Sarah Connor")
                    .age(28)
                    .position("Senior Backend Developer")
                    .departmentId(it.getId())
                    .build());

            organizationService.createEmployee(EmployeeRequest.builder()
                    .name("Michael Scott")
                    .age(42)
                    .position("HR Specialist")
                    .departmentId(hr.getId())
                    .build());

            log.info("Initial Organization seed data loaded successfully.");
        }
    }
}
