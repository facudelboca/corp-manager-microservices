package com.corpmanager.projectservice.loader;

import com.corpmanager.projectservice.model.Project;
import com.corpmanager.projectservice.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class ProjectDataLoader implements CommandLineRunner {

    private final ProjectRepository projectRepository;

    @Override
    public void run(String... args) throws Exception {
        if (projectRepository.count() == 0) {
            projectRepository.save(Project.builder()
                    .name("Sistema de Finanzas AI")
                    .description("Desarrollo de plataforma corporativa impulsada por IA")
                    .status("ACTIVE")
                    .employeeIds(Set.of(1L, 3L))
                    .build());
            projectRepository.save(Project.builder()
                    .name("Campaña de Marketing 2026")
                    .description("Estrategia digital de lanzamiento anual")
                    .status("PLANNING")
                    .employeeIds(Set.of(4L))
                    .build());
            System.out.println("--- Creados proyectos de prueba ---");
        }
    }
}
