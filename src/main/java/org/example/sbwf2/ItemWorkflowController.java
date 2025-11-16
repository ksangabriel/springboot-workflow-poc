package org.example.sbwf2;

import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.task.api.Task;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
public class ItemWorkflowController {

    private final RuntimeService runtimeService;
    private final TaskService taskService;

    public ItemWorkflowController(RuntimeService runtimeService,
                                  TaskService taskService) {
        this.runtimeService = runtimeService;
        this.taskService = taskService;
    }

    /**
     * Step 1: user1 posts an item
     */
    @PostMapping("/items")
    public ResponseEntity<Map<String, Object>> createItem(@RequestBody CreateItemRequest request) {

        // In a real app you would save this item in your own DB and get an itemId
        String itemId = UUID.randomUUID().toString();

        Map<String, Object> vars = new HashMap<>();
        vars.put("itemId", itemId);
        vars.put("title", request.getTitle());
        vars.put("description", request.getDescription());
        vars.put("createdBy", request.getCreatedBy());

        // Start the Flowable process
        var instance = runtimeService.startProcessInstanceByKey("itemUpdateProcess", vars);

        Map<String, Object> response = new HashMap<>();
        response.put("itemId", itemId);
        response.put("processInstanceId", instance.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Step 2a: list tasks for user2 (or any user)
     */
    @GetMapping("/tasks")
    public List<Map<String, Object>> getTasks(@RequestParam String username) {
        List<Task> tasks = taskService.createTaskQuery()
                .taskAssignee(username)
                .list();

        List<Map<String, Object>> result = new ArrayList<>();

        for (Task task : tasks) {
            Map<String, Object> t = new HashMap<>();
            t.put("taskId", task.getId());
            t.put("name", task.getName());
            t.put("assignee", task.getAssignee());
            t.put("processInstanceId", task.getProcessInstanceId());
            result.add(t);
        }

        return result;
    }

    /**
     * Step 2b: only user2 can complete the update task
     */
//    @PostMapping("/tasks/{taskId}/complete")
//    public ResponseEntity<String> completeTask(@PathVariable String taskId,
//                                               @RequestParam String username,
//                                               @RequestBody(required = false) Map<String, Object> updateData) {
//
//        Task task = taskService.createTaskQuery()
//                .taskId(taskId)
//                .singleResult();
//
//        if (task == null) {
//            return ResponseEntity.status(HttpStatus.NOT_FOUND)
//                    .body("Task not found");
//        }
//
//        // Enforce: only the user assigned to the task can complete it.
//        // In our BPMN we set assignee="user2", so only user2 can do it.
//        if (!username.equals(task.getAssignee())) {
//            return ResponseEntity.status(HttpStatus.FORBIDDEN)
//                    .body("Only " + task.getAssignee() + " can complete this task");
//        }
//
//        // Optional: update process variables based on the body (e.g. modified item fields)
//        if (updateData != null && !updateData.isEmpty()) {
//            taskService.setVariables(taskId, updateData);
//        }
//
//        taskService.complete(taskId);
//
//        return ResponseEntity.ok("Task " + taskId + " completed by " + username);
//    }

    @PostMapping("/tasks/{taskId}/complete")
    public ResponseEntity<String> completeTask(@PathVariable String taskId,
                                               @RequestParam String username,
                                               @RequestBody(required = false) Map<String, Object> updateData) {

        Task task = taskService.createTaskQuery()
                .taskId(taskId)
                .singleResult();

        if (task == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Task not found");
        }

        // Enforce: only assignee can complete
        if (!username.equals(task.getAssignee())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Only " + task.getAssignee() + " can complete this task");
        }

        // NEW: enforce creator != updater
        // Get process variables
        Map<String, Object> vars = taskService.getVariables(task.getId());
        String createdBy = (String) vars.get("createdBy");

        if (username.equals(createdBy)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("The creator of the item is not allowed to update it.");
        }

        // Optional: store updated fields
        if (updateData != null && !updateData.isEmpty()) {
            taskService.setVariables(taskId, updateData);
        }

        taskService.complete(taskId);
        return ResponseEntity.ok("Task " + taskId + " completed by " + username);
    }

}
