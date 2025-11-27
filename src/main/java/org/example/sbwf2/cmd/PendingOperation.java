package org.example.sbwf2.cmd;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "PENDING_OPERATION")
public class PendingOperation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "COMMAND_TYPE", nullable = false, length = 255)
    private String commandType;

    @Lob
    @Column(name = "COMMAND_PAYLOAD", nullable = false)
    private String commandPayload;   // JSON

    @Column(name = "STATUS", nullable = false, length = 50)
    private String status;           // PENDING / DONE / REJECTED / FAILED...

    @Column(name = "REQUESTED_BY", length = 200)
    private String requestedBy;

    @Column(name = "APPROVED_BY", length = 200)
    private String approvedBy;

    @Column(name = "CORRELATION_ID", length = 200)
    private String correlationId;

    @Column(name = "CREATED_AT")
    private Instant createdAt;

    @Column(name = "UPDATED_AT")
    private Instant updatedAt;

    // getters and setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCommandType() { return commandType; }
    public void setCommandType(String commandType) { this.commandType = commandType; }

    public String getCommandPayload() { return commandPayload; }
    public void setCommandPayload(String commandPayload) { this.commandPayload = commandPayload; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRequestedBy() { return requestedBy; }
    public void setRequestedBy(String requestedBy) { this.requestedBy = requestedBy; }

    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }

    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}