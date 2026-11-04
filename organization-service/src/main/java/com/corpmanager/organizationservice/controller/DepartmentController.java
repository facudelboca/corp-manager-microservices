package com.corpmanager.organizationservice.controller;

import com.corpmanager.organizationservice.dto.DepartmentRequest;
import com.corpmanager.organizationservice.dto.DepartmentResponse;
import com.corpmanager.organizationservice.service.OrganizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/organization/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final OrganizationService organizationService;

    @PostMapping
    public ResponseEntity<DepartmentResponse> createDepartment(@RequestBody DepartmentRequest request) {
        DepartmentResponse response = organizationService.createDepartment(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<DepartmentResponse>> findAllDepartments() {
        return ResponseEntity.ok(organizationService.findAllDepartments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DepartmentResponse> findDepartmentById(@PathVariable Long id) {
        return ResponseEntity.ok(organizationService.findDepartmentById(id));
    }
}
