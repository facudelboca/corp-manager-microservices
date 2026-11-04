package com.corpmanager.projectservice.listener;

import com.corpmanager.projectservice.config.RabbitMQConfig;
import com.corpmanager.projectservice.dto.EmployeeEvent;
import com.corpmanager.projectservice.model.ProjectMember;
import com.corpmanager.projectservice.repository.ProjectMemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EmployeeEventListener {

    private final ProjectMemberRepository projectMemberRepository;

    @RabbitListener(queues = RabbitMQConfig.PROJECT_EMPLOYEE_QUEUE)
    public void handleEmployeeEvent(EmployeeEvent event) {
        log.info("Received Employee event in Project Service: {}", event);

        if ("DELETED".equalsIgnoreCase(event.getEventType())) {
            projectMemberRepository.deleteById(event.getId());
            log.info("Removed ProjectMember id={}", event.getId());
        } else {
            ProjectMember member = ProjectMember.builder()
                    .id(event.getId())
                    .name(event.getName())
                    .position(event.getPosition())
                    .age(event.getAge())
                    .departmentId(event.getDepartmentId())
                    .departmentName(event.getDepartmentName())
                    .build();
            projectMemberRepository.save(member);
            log.info("Saved/Updated ProjectMember projection: id={}, name={}", member.getId(), member.getName());
        }
    }
}
