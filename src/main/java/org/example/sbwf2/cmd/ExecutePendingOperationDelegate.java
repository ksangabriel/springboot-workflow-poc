package org.example.sbwf2.cmd;

import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component("executePendingOperationDelegate")
public class ExecutePendingOperationDelegate implements JavaDelegate {

    private final PendingOperationRepository repo;
    private final OperationCommandExecutor executor;
//    private final CommandPayloadValidator validator;

    public ExecutePendingOperationDelegate(PendingOperationRepository repo,
                                           OperationCommandExecutor executor) {
        this.repo = repo;
        this.executor = executor;
//        this.validator = validator;
    }

    @Override
    public void execute(DelegateExecution execution) {
        Long opId = (Long) execution.getVariable("pendingOperationId");
        String approverId = (String) execution.getVariable("approverId");

        PendingOperation op = repo.findById(opId)
                .orElseThrow(() -> new IllegalStateException("PendingOperation not found: " + opId));

        if (!"PENDING".equals(op.getStatus())) {
            return; // idempotency
        }

        // Validate payload again before execution (defensive)
//        validator.validate(op.getCommandType(), op.getCommandPayload());

        op.setStatus("APPROVED");
        op.setApprovedBy(approverId);
        repo.save(op);

        // For POC, execute synchronously
        executor.execute(op.getCommandType(), op.getCommandPayload());

        op.setStatus("DONE");
        op.setUpdatedAt(Instant.now());
        repo.save(op);
    }
}