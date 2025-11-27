package org.example.sbwf2.cmd;

import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component("rejectPendingOperationDelegate")
public class RejectPendingOperationDelegate implements JavaDelegate {

    private final PendingOperationRepository repo;

    public RejectPendingOperationDelegate(PendingOperationRepository repo) {
        this.repo = repo;
    }

    @Override
    public void execute(DelegateExecution execution) {
        Long opId = (Long) execution.getVariable("pendingOperationId");
        String approverId = (String) execution.getVariable("approverId");

        PendingOperation op = repo.findById(opId)
                .orElseThrow(() -> new IllegalStateException("PendingOperation not found: " + opId));

        op.setStatus("REJECTED");
        op.setApprovedBy(approverId);
        op.setUpdatedAt(Instant.now());
        repo.save(op);
    }
}