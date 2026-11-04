package com.corpmanager.projectservice.controller;

import com.corpmanager.projectservice.client.EmployeeClient;
import com.corpmanager.projectservice.model.Task;
import com.corpmanager.projectservice.repository.ProjectRepository;
import com.corpmanager.projectservice.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProjectController.class)
public class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProjectRepository projectRepository;

    @MockBean
    private TaskRepository taskRepository;

    @MockBean
    private com.corpmanager.projectservice.repository.ProjectMemberRepository projectMemberRepository;

    @Test
    public void testGetProjectStatistics() throws Exception {
        Long projectId = 1L;
        List<Task> mockTasks = Arrays.asList(
                new Task(1L, projectId, "Task 1", "Desc 1", 101L, LocalDate.now(), "DONE"),
                new Task(2L, projectId, "Task 2", "Desc 2", 102L, LocalDate.now(), "IN_PROGRESS"),
                new Task(3L, projectId, "Task 3", "Desc 3", 101L, LocalDate.now(), "TODO")
        );

        given(taskRepository.findByProjectId(projectId)).willReturn(mockTasks);

        mockMvc.perform(get("/api/v1/project/{id}/statistics", projectId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(projectId))
                .andExpect(jsonPath("$.totalTasks").value(3))
                .andExpect(jsonPath("$.completedTasks").value(1))
                .andExpect(jsonPath("$.inProgressTasks").value(1))
                .andExpect(jsonPath("$.todoTasks").value(1))
                .andExpect(jsonPath("$.completionPercentage").value(33.33333333333333));
    }
}
