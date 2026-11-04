package com.corpmanager.projectservice.controller;

import com.corpmanager.projectservice.client.EmployeeClient;
import com.corpmanager.projectservice.model.Employee;
import com.corpmanager.projectservice.model.Project;
import com.corpmanager.projectservice.model.Task;
import com.corpmanager.projectservice.repository.ProjectRepository;
import com.corpmanager.projectservice.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/v1/project")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final com.corpmanager.projectservice.repository.ProjectMemberRepository projectMemberRepository;

    @GetMapping
    public ResponseEntity<List<Project>> findAll() {
        log.info("Find all projects");
        return ResponseEntity.ok(projectRepository.findAll());
    }

    @GetMapping("/members")
    public ResponseEntity<List<com.corpmanager.projectservice.model.ProjectMember>> findAllMembers() {
        log.info("Find all locally projected project members");
        return ResponseEntity.ok(projectMemberRepository.findAll());
    }

    @PostMapping
    public ResponseEntity<Project> create(@RequestBody Project project) {
        log.info("Create project: {}", project);
        return ResponseEntity.ok(projectRepository.save(project));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Project> findById(@PathVariable Long id) {
        log.info("Find project by id: {}", id);
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        return ResponseEntity.ok(project);
    }

    @GetMapping("/{id}/details")
    public ResponseEntity<Project> getProjectDetails(@PathVariable Long id) {
        log.info("Get project details with local member projection for project: {}", id);
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (project.getEmployeeIds() != null && !project.getEmployeeIds().isEmpty()) {
            List<Employee> resolvedEmployees = projectMemberRepository.findAllById(project.getEmployeeIds()).stream()
                    .map(m -> new Employee(m.getId(), m.getDepartmentId(), m.getName(), m.getAge(), m.getPosition()))
                    .collect(Collectors.toList());
            project.setEmployees(resolvedEmployees);
        }

        return ResponseEntity.ok(project);
    }

    @GetMapping("/{id}/statistics")
    public ResponseEntity<Map<String, Object>> getProjectStatistics(@PathVariable Long id) {
        log.info("Get project statistics for project: {}", id);
        List<Task> tasks = taskRepository.findByProjectId(id);

        long totalTasks = tasks.size();
        long completedTasks = tasks.stream()
                .filter(t -> "DONE".equalsIgnoreCase(t.getStatus()))
                .count();

        long inProgressTasks = tasks.stream()
                .filter(t -> "IN_PROGRESS".equalsIgnoreCase(t.getStatus()))
                .count();

        long todoTasks = tasks.stream()
                .filter(t -> "TODO".equalsIgnoreCase(t.getStatus()))
                .count();

        double completionPercentage = totalTasks > 0 ? ((double) completedTasks / totalTasks) * 100 : 0.0;

        Map<String, Object> stats = Map.of(
                "projectId", id,
                "totalTasks", totalTasks,
                "completedTasks", completedTasks,
                "inProgressTasks", inProgressTasks,
                "todoTasks", todoTasks,
                "completionPercentage", completionPercentage
        );

        return ResponseEntity.ok(stats);
    }
}
