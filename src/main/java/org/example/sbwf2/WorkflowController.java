package org.example.sbwf2;

import org.flowable.engine.RuntimeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/workflows")
public class WorkflowController {

    private final RuntimeService runtimeService;

    public WorkflowController(RuntimeService runtimeService) {
        this.runtimeService = runtimeService;
    }

    @PostMapping("/demo")
    public ResponseEntity<Map<String, Object>> startDemo(@RequestBody(required = false) Map<String, Object> vars) {
        if (vars == null) {
            vars = new HashMap<>();
        }

        var instance = runtimeService.startProcessInstanceByKey("demoProcess", vars);

        Map<String, Object> response = new HashMap<>();
        response.put("processInstanceId", instance.getId());
        response.put("definitionId", instance.getProcessDefinitionId());
        return ResponseEntity.ok(response);
    }
}

