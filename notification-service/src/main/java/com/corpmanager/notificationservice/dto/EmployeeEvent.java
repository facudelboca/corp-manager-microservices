package com.corpmanager.notificationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeEvent implements Serializable {
    private Long id;
    private String name;
    private String position;
    private int age;
    private Long departmentId;
    private String departmentName;
    private String eventType;
}
