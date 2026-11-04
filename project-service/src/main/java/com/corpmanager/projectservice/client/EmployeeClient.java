package com.corpmanager.projectservice.client;

import com.corpmanager.projectservice.model.Employee;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "employee-service")
public interface EmployeeClient {

    @GetMapping("/api/v1/employee/{id}")
    Employee findById(@PathVariable("id") Long id);
}
