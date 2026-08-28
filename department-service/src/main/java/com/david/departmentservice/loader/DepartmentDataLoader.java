package com.david.departmentservice.loader;

import com.david.departmentservice.model.Department;
import com.david.departmentservice.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DepartmentDataLoader implements CommandLineRunner {

    private final DepartmentRepository departmentRepository;

    @Override
    public void run(String... args) throws Exception {
        if (departmentRepository.count() == 0) {
            departmentRepository.save(Department.builder().name("Desarrollo").build());
            departmentRepository.save(Department.builder().name("Recursos Humanos").build());
            departmentRepository.save(Department.builder().name("Marketing").build());
            System.out.println("--- Creados departamentos de prueba ---");
        }
    }
}
