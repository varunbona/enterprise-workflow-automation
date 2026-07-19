package com.varun.workflow.service;

import com.varun.workflow.dto.request.TaskRequest;
import com.varun.workflow.dto.response.TaskResponse;
import com.varun.workflow.entity.Role;
import com.varun.workflow.entity.TaskStatus;
import com.varun.workflow.entity.User;
import com.varun.workflow.entity.WorkflowTask;
import com.varun.workflow.exception.ResourceNotFoundException;
import com.varun.workflow.repository.ApprovalRepository;
import com.varun.workflow.repository.TaskRepository;
import com.varun.workflow.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ApprovalRepository approvalRepository;

    @InjectMocks
    private TaskService taskService;

    private User manager;

    @BeforeEach
    void setUp() {
        manager = User.builder()
                .id(1L)
                .fullName("Priya Manager")
                .email("priya@example.com")
                .role(Role.MANAGER)
                .build();
    }

    @Test
    void createTask_savesTaskWithOpenStatus() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Set up quarterly report pipeline");
        request.setDescription("Automate the quarterly report generation");

        when(taskRepository.save(any(WorkflowTask.class))).thenAnswer(invocation -> {
            WorkflowTask task = invocation.getArgument(0);
            task.setId(100L);
            return task;
        });

        TaskResponse response = taskService.createTask(request, manager);

        assertThat(response.getId()).isEqualTo(100L);
        assertThat(response.getStatus()).isEqualTo(TaskStatus.OPEN);
        assertThat(response.getTitle()).isEqualTo("Set up quarterly report pipeline");
        assertThat(response.getCreatedByEmail()).isEqualTo("priya@example.com");
    }

    @Test
    void getTask_throwsWhenTaskDoesNotExist() {
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTask(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void createTask_lookupFailsWhenAssigneeDoesNotExist() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Assign to missing user");
        request.setAssignedToId(42L);

        when(userRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.createTask(request, manager))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("42");
    }
}
