package com.corpmanager.organizationservice.service;

import com.corpmanager.organizationservice.dto.DepartmentRequest;
import com.corpmanager.organizationservice.dto.DepartmentResponse;
import com.corpmanager.organizationservice.dto.EmployeeRequest;
import com.corpmanager.organizationservice.dto.EmployeeResponse;
import com.corpmanager.organizationservice.event.EmployeeEvent;
import com.corpmanager.organizationservice.model.Department;
import com.corpmanager.organizationservice.model.Employee;
import com.corpmanager.organizationservice.repository.DepartmentRepository;
import com.corpmanager.organizationservice.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrganizationService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final EmployeeEventPublisher eventPublisher;

    // --- DEPARTMENTS ---

    @Transactional
    public DepartmentResponse createDepartment(DepartmentRequest request) {
        Department department = Department.builder()
                .name(request.getName())
                .build();
        Department saved = departmentRepository.save(department);
        log.info("Created department: id={}, name={}", saved.getId(), saved.getName());
        return mapToDepartmentResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> findAllDepartments() {
        return departmentRepository.findAll().stream()
                .map(this::mapToDepartmentResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DepartmentResponse findDepartmentById(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found with id: " + id));
        return mapToDepartmentResponse(department);
    }

    // --- EMPLOYEES ---

    @Transactional
    public EmployeeResponse createEmployee(EmployeeRequest request) {
        Department department = null;
        if (request.getDepartmentId() != null) {
            department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new RuntimeException("Department not found with id: " + request.getDepartmentId()));
        }

        Employee employee = Employee.builder()
                .name(request.getName())
                .age(request.getAge())
                .position(request.getPosition())
                .department(department)
                .build();

        Employee saved = employeeRepository.save(employee);
        log.info("Created employee: id={}, name={}", saved.getId(), saved.getName());

        // Publish EmployeeCreated Event
        EmployeeEvent event = EmployeeEvent.builder()
                .id(saved.getId())
                .name(saved.getName())
                .age(saved.getAge())
                .position(saved.getPosition())
                .departmentId(saved.getDepartmentId())
                .departmentName(department != null ? department.getName() : null)
                .eventType("CREATED")
                .build();
        eventPublisher.publishEmployeeEvent(event);

        return mapToEmployeeResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> findAllEmployees() {
        return employeeRepository.findAll().stream()
                .map(this::mapToEmployeeResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
        return mapToEmployeeResponse(employee);
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> findEmployeesByDepartment(Long departmentId) {
        return employeeRepository.findByDepartmentId(departmentId).stream()
                .map(this::mapToEmployeeResponse)
                .toList();
    }

    // --- MAPPERS ---

    public DepartmentResponse mapToDepartmentResponse(Department department) {
        List<EmployeeResponse> employeeResponses = department.getEmployees() != null
                ? department.getEmployees().stream().map(this::mapToEmployeeResponse).toList()
                : Collections.emptyList();

        return DepartmentResponse.builder()
                .id(department.getId())
                .name(department.getName())
                .employees(employeeResponses)
                .build();
    }

    public EmployeeResponse mapToEmployeeResponse(Employee employee) {
        return EmployeeResponse.builder()
                .id(employee.getId())
                .name(employee.getName())
                .age(employee.getAge())
                .position(employee.getPosition())
                .departmentId(employee.getDepartmentId())
                .departmentName(employee.getDepartment() != null ? employee.getDepartment().getName() : null)
                .build();
    }
}
