package org.example.sbwf2.cmd.cc;

import org.example.sbwf2.cmd.CustomerService;
import org.example.sbwf2.cmd.OperationCommandHandler;
import org.springframework.stereotype.Component;

@Component
public class CreateCustomerHandler implements OperationCommandHandler<CreateCustomerCommand> {

    private final CustomerService customerService;

    public CreateCustomerHandler(CustomerService customerService) {
        this.customerService = customerService;
    }

    @Override
    public String getSupportedType() {
        return "CREATE_CUSTOMER";
    }

    @Override
    public void execute(CreateCustomerCommand cmd) {
        customerService.createCustomer(cmd.getCustomerName(), cmd.getEmail(), cmd.getCreditLimit());
    }
}