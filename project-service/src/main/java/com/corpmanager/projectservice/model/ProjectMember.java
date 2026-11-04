package com.corpmanager.projectservice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "project_members")
public class ProjectMember {

    @Id
    private Long id; // Same id as Employee id in organization-service

    private String name;
    private String position;
    private int age;
    private Long departmentId;
    private String departmentName;
}
