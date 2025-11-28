package org.example.sbwf2.cmd;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.sbwf2.cmd.cc.CreateCustomerCommand;
import org.flowable.engine.RuntimeService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Service
public class OperationRequestService {

    private final PendingOperationRepository repo;
    private final ObjectMapper objectMapper;
    private final RuntimeService runtimeService;
//    private final CommandPayloadValidator validator;

    public OperationRequestService(PendingOperationRepository repo,
                                   ObjectMapper objectMapper,
                                   RuntimeService runtimeService) {
        this.repo = repo;
        this.objectMapper = objectMapper;
        this.runtimeService = runtimeService;
//        this.validator = validator;
    }

    public PendingOperation requestUpdateCustomerLimit(UpdateCustomerLimitCommand cmd,
                                                       String requesterId) {
        String json = toJson(cmd);

        // Validate command payload before saving
//        validator.validate(cmd.getType(), json);

        PendingOperation op = new PendingOperation();
        op.setCommandType(cmd.getType());
        op.setCommandPayload(json);
        op.setStatus("PENDING");
        op.setRequestedBy(requesterId);
        op.setCreatedAt(Instant.now());
        repo.save(op);

        Map<String, Object> vars = new HashMap<>();
        vars.put("pendingOperationId", op.getId());
        vars.put("requesterId", requesterId);
        vars.put("commandType", cmd.getType());

        runtimeService.startProcessInstanceByKey(
                "approvalProcess",
                op.getId().toString(),
                vars
        );

        return op;
    }


    public PendingOperation requestCreateCustomer(CreateCustomerCommand cmd,
                                                  String requesterId) {
        String json = toJson(cmd);

        // Validate command payload before saving
//        validator.validate(cmd.getType(), json);

        PendingOperation op = new PendingOperation();
        op.setCommandType(cmd.getType());
        op.setCommandPayload(json);
        op.setStatus("PENDING");
        op.setRequestedBy(requesterId);
        op.setCreatedAt(Instant.now());
        repo.save(op);

        Map<String, Object> vars = new HashMap<>();
        vars.put("pendingOperationId", op.getId());
        vars.put("requesterId", requesterId);
        vars.put("commandType", cmd.getType());

        runtimeService.startProcessInstanceByKey(
                "createCustomerApprovalProcess",
                op.getId().toString(),
                vars
        );

        return op;
    }

    private String toJson(OperationCommand cmd) {
        try {
            return objectMapper.writeValueAsString(cmd);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}