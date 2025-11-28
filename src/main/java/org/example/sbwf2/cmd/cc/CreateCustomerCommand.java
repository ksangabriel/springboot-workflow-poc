package org.example.sbwf2.cmd.cc;

import lombok.Data;
import org.example.sbwf2.cmd.OperationCommand;

@Data
public class CreateCustomerCommand implements OperationCommand {


    private String customerName;
    private Integer creditLimit;
    private String email;

    @Override
    public String getType() {
        return "CREATE_CUSTOMER";
    }

}
