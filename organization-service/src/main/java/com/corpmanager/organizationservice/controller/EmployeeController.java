package com.corpmanager.organizationservice.controller;

import com.corpmanager.organizationservice.dto.EmployeeRequest;
import com.corpmanager.organizationservice.dto.EmployeeResponse;
import com.corpmanager.organizationservice.service.OrganizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/organization/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final OrganizationService organizationService;

    @PostMapping
    public ResponseEntity<EmployeeResponse> createEmployee(@RequestBody EmployeeRequest request) {
        EmployeeResponse response = organizationService.createEmployee(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<EmployeeResponse>> findAllEmployees() {
        return ResponseEntity.ok(organizationService.findAllEmployees());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponse> findEmployeeById(@PathVariable Long id) {
        return ResponseEntity.ok(organizationService.findEmployeeById(id));
    }

    @GetMapping("/department/{departmentId}")
    public ResponseEntity<List<EmployeeResponse>> findEmployeesByDepartment(@PathVariable Long departmentId) {
        return ResponseEntity.ok(organizationService.findEmployeesByDepartment(departmentId));
    }
}
