package com.corpmanager.projectservice.controller;

import com.corpmanager.projectservice.model.Task;
import com.corpmanager.projectservice.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/project/task")
@RequiredArgsConstructor
public class TaskController {

    private final TaskRepository taskRepository;

    @GetMapping
    public ResponseEntity<List<Task>> findAll() {
        log.info("Find all tasks");
        return ResponseEntity.ok(taskRepository.findAll());
    }

    @PostMapping
    public ResponseEntity<Task> create(@RequestBody Task task) {
        log.info("Create task: {}", task);
        if (task.getStatus() == null || task.getStatus().isEmpty()) {
            task.setStatus("TODO");
        }
        return ResponseEntity.ok(taskRepository.save(task));
    }

    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<Task>> findByProjectId(@PathVariable Long projectId) {
        log.info("Find tasks by project id: {}", projectId);
        return ResponseEntity.ok(taskRepository.findByProjectId(projectId));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<Task>> findByEmployeeId(@PathVariable Long employeeId) {
        log.info("Find tasks by employee id: {}", employeeId);
        return ResponseEntity.ok(taskRepository.findByAssignedEmployeeId(employeeId));
    }
}
