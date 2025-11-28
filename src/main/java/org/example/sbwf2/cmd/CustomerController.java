package org.example.sbwf2.cmd;


import org.example.sbwf2.cmd.cc.CreateCustomerCommand;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final OperationRequestService operationRequestService;

    public CustomerController(CustomerService customerService,
                              OperationRequestService operationRequestService) {
        this.customerService = customerService;
        this.operationRequestService = operationRequestService;
    }

    // --- 1) Create new customer (no approval) ---

    @PostMapping
    public PendingOperation createCustomer(@RequestBody CreateCustomerRequest request,
                                   @RequestHeader("X-User-Id") String userId) {


        CreateCustomerCommand cmd = new CreateCustomerCommand();
        // you can log/audit userId as "created by" if you want
//        return customerService.createCustomer(
//                request.name(),
//                request.email(),
//                request.creditLimit()
//        );

        cmd.setCustomerName(request.name);
        cmd.setEmail(request.email);
        cmd.setCreditLimit(request.creditLimit);

        return operationRequestService.requestCreateCustomer(cmd, userId);

    }

    // DTO for create customer
    public record CreateCustomerRequest(
            String name,
            String email,
            Integer creditLimit
    ) {}

    // --- 2) Request to update customer limit (goes through Flowable approval) ---

    @PostMapping("/{id}/limit-request")
    public PendingOperation requestLimitChange(@PathVariable("id") Long customerId,
                                               @RequestBody UpdateLimitRequest dto,
                                               @RequestHeader("X-User-Id") String userId) {

        UpdateCustomerLimitCommand cmd = new UpdateCustomerLimitCommand();
        cmd.setCustomerId(customerId);
        cmd.setNewLimit(dto.newLimit());
        cmd.setExpectedVersion(dto.expectedVersion());

        return operationRequestService.requestUpdateCustomerLimit(cmd, userId);
    }

    // DTO for limit change request
    public record UpdateLimitRequest(
            Integer newLimit,
            Long expectedVersion
    ) {}
}