package org.example.sbwf2.cmd;

public class UpdateCustomerLimitCommand implements OperationCommand {


    private Long customerId;
    private Integer newLimit;
    private Long expectedVersion;

    @Override
    public String getType() {
        return "UPDATE_CUSTOMER_LIMIT";
    }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public Integer getNewLimit() { return newLimit; }
    public void setNewLimit(Integer newLimit) { this.newLimit = newLimit; }

    public Long getExpectedVersion() { return expectedVersion; }
    public void setExpectedVersion(Long expectedVersion) { this.expectedVersion = expectedVersion; }
}
