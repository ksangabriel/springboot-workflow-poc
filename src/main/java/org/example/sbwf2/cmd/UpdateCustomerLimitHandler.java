package org.example.sbwf2.cmd;

import org.springframework.stereotype.Component;

@Component
public class UpdateCustomerLimitHandler implements OperationCommandHandler<UpdateCustomerLimitCommand> {

    private final CustomerService customerService;

    public UpdateCustomerLimitHandler(CustomerService customerService) {
        this.customerService = customerService;
    }

    @Override
    public String getSupportedType() {
        return "UPDATE_CUSTOMER_LIMIT";
    }

    @Override
    public void execute(UpdateCustomerLimitCommand cmd) {
        customerService.updateLimit(cmd.getCustomerId(), cmd.getNewLimit(), cmd.getExpectedVersion());
    }
}