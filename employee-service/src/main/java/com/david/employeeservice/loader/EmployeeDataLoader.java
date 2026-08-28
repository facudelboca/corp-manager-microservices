package com.david.employeeservice.loader;

import com.david.employeeservice.model.Employee;
import com.david.employeeservice.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmployeeDataLoader implements CommandLineRunner {

    private final EmployeeRepository employeeRepository;

    @Override
    public void run(String... args) throws Exception {
        if (employeeRepository.count() == 0) {
            employeeRepository.save(Employee.builder().name("Juan Pérez").age(30).position("Senior Developer").departmentId(1L).build());
            employeeRepository.save(Employee.builder().name("Ana Gómez").age(28).position("HR Specialist").departmentId(2L).build());
            employeeRepository.save(Employee.builder().name("Carlos Rodríguez").age(35).position("Tech Lead").departmentId(1L).build());
            employeeRepository.save(Employee.builder().name("María López").age(26).position("Marketing Analyst").departmentId(3L).build());
            System.out.println("--- Creados empleados de prueba ---");
        }
    }
}
