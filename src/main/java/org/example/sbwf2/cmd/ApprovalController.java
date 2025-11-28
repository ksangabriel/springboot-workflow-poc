package org.example.sbwf2.cmd;

import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.identitylink.api.IdentityLink;
import org.flowable.task.api.Task;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/approvals")
public class ApprovalController {

    private final TaskService taskService;
    private final RuntimeService runtimeService;
    private final PendingOperationRepository pendingOperationRepository;

    public ApprovalController(TaskService taskService,
                              RuntimeService runtimeService,
                              PendingOperationRepository pendingOperationRepository) {
        this.taskService = taskService;
        this.runtimeService = runtimeService;
        this.pendingOperationRepository = pendingOperationRepository;
    }

    // 1) List pending approval tasks for the current approver
    @GetMapping("/pending")
    public List<ApprovalTaskDto> listPendingApprovals(
            @RequestHeader("X-User-Id") String userId) {

        // Simplest: tasks where user is candidate or assigned
        List<Task> tasks = taskService.createTaskQuery()
                .taskCandidateOrAssigned(userId)
                .processDefinitionKey("approvalProcess")
                .list();

        return tasks.stream()
                .map(task -> {
                    Long pendingOperationId = (Long) runtimeService.getVariable(
                            task.getProcessInstanceId(), "pendingOperationId");

                    PendingOperation op = pendingOperationRepository.findById(pendingOperationId)
                            .orElse(null);

                    return new ApprovalTaskDto(
                            task.getId(),
                            task.getName(),
                            pendingOperationId,
                            op != null ? op.getCommandType() : null,
                            op != null ? op.getStatus() : null
                    );
                })
                .collect(Collectors.toList());
    }


    @GetMapping("/pending-create-customer")
    public List<ApprovalTaskDto> listPendingApprovalsCC(
            @RequestHeader("X-User-Id") String userId) {

        // Simplest: tasks where user is candidate or assigned
        List<Task> tasks = taskService.createTaskQuery()
                .taskCandidateOrAssigned(userId)
                .processDefinitionKey("createCustomerApprovalProcess")
                .list();

        return tasks.stream()
                .map(task -> {
                    Long pendingOperationId = (Long) runtimeService.getVariable(
                            task.getProcessInstanceId(), "pendingOperationId");

                    PendingOperation op = pendingOperationRepository.findById(pendingOperationId)
                            .orElse(null);

                    return new ApprovalTaskDto(
                            task.getId(),
                            task.getName(),
                            pendingOperationId,
                            op != null ? op.getCommandType() : null,
                            op != null ? op.getStatus() : null
                    );
                })
                .collect(Collectors.toList());
    }

    // 2) Approve a specific task
    @PostMapping("/{taskId}/approve")
    public void approve(@PathVariable String taskId,
                        @RequestHeader("X-User-Id") String approverId) {

        Task task = taskService.createTaskQuery()
                .taskId(taskId)
                .singleResult();

        if (task == null) {
            throw new IllegalArgumentException("Task not found: " + taskId);
        }

        // Optionally check that approverId is allowed to approve this task
        // via candidate group, WPA, etc.

        Map<String, Object> vars = Map.of(
                "approved", true,
                "approverId", approverId
        );

        taskService.complete(taskId, vars);
    }

    // 3) Reject a specific task
    @PostMapping("/{taskId}/reject")
    public void reject(@PathVariable String taskId,
                       @RequestHeader("X-User-Id") String approverId) {

        Task task = taskService.createTaskQuery()
                .taskId(taskId)
                .singleResult();

        if (task == null) {
            throw new IllegalArgumentException("Task not found: " + taskId);
        }

        Map<String, Object> vars = Map.of(
                "approved", false,
                "approverId", approverId
        );

        taskService.complete(taskId, vars);
    }

    public record ApprovalTaskDto(
            String taskId,
            String taskName,
            Long pendingOperationId,
            String commandType,
            String pendingStatus
    ) {}



    @GetMapping("/pending-detailed")
    public List<ApprovalTaskDetailsDto> listPendingApprovalsDetailed() {

        List<Task> tasks = taskService.createTaskQuery()
                .processDefinitionKey("approvalProcess")
                .list();

        return tasks.stream()
                .map(task -> {
                    // process variable linking to your business row
                    Long pendingOperationId = (Long) runtimeService.getVariable(
                            task.getProcessInstanceId(), "pendingOperationId");

                    PendingOperation op = pendingOperationRepository.findById(pendingOperationId)
                            .orElse(null);

                    // identity links (candidate groups/users)
                    List<IdentityLink> links = taskService.getIdentityLinksForTask(task.getId());
                    List<String> candidateGroups = links.stream()
                            .filter(l -> "candidate".equals(l.getType()) && l.getGroupId() != null)
                            .map(IdentityLink::getGroupId)
                            .toList();

                    List<String> candidateUsers = links.stream()
                            .filter(l -> "candidate".equals(l.getType()) && l.getUserId() != null)
                            .map(IdentityLink::getUserId)
                            .toList();

                    return new ApprovalTaskDetailsDto(
                            task.getId(),
                            task.getName(),
                            task.getAssignee(),       // null if not yet claimed
                            candidateGroups,
                            candidateUsers,
                            pendingOperationId,
                            op != null ? op.getCommandType() : null,
                            op != null ? op.getStatus() : null
                    );
                })
                .toList();
    }


    @GetMapping("/pending-detailed-create-customer")
    public List<ApprovalTaskDetailsDto> listPendingApprovalsDetailedCC() {

        List<Task> tasks = taskService.createTaskQuery()
                .processDefinitionKey("createCustomerApprovalProcess")
                .list();

        return tasks.stream()
                .map(task -> {
                    // process variable linking to your business row
                    Long pendingOperationId = (Long) runtimeService.getVariable(
                            task.getProcessInstanceId(), "pendingOperationId");

                    PendingOperation op = pendingOperationRepository.findById(pendingOperationId)
                            .orElse(null);

                    // identity links (candidate groups/users)
                    List<IdentityLink> links = taskService.getIdentityLinksForTask(task.getId());
                    List<String> candidateGroups = links.stream()
                            .filter(l -> "candidate".equals(l.getType()) && l.getGroupId() != null)
                            .map(IdentityLink::getGroupId)
                            .toList();

                    List<String> candidateUsers = links.stream()
                            .filter(l -> "candidate".equals(l.getType()) && l.getUserId() != null)
                            .map(IdentityLink::getUserId)
                            .toList();

                    return new ApprovalTaskDetailsDto(
                            task.getId(),
                            task.getName(),
                            task.getAssignee(),       // null if not yet claimed
                            candidateGroups,
                            candidateUsers,
                            pendingOperationId,
                            op != null ? op.getCommandType() : null,
                            op != null ? op.getStatus() : null
                    );
                })
                .toList();
    }


    public record ApprovalTaskDetailsDto(
            String taskId,
            String taskName,
            String assignee,
            List<String> candidateGroups,
            List<String> candidateUsers,
            Long pendingOperationId,
            String commandType,
            String pendingStatus
    ) {}


    @PostMapping("/{taskId}/claim")
    public void claim(@PathVariable String taskId,
                      @RequestHeader("X-User-Id") String approverId) {

        Task task = taskService.createTaskQuery()
                .taskId(taskId)
                .singleResult();

        if (task == null) {
            throw new IllegalArgumentException("Task not found: " + taskId);
        }

        // Optionally: check if approverId really belongs to group APPROVERS via WPA or Flowable Identity

        taskService.claim(taskId, approverId);
    }

}