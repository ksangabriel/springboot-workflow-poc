package org.example.sbwf2.cmd;

import org.springframework.stereotype.Service;

import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class CustomerService {

    private final CustomerRepository repo;

    public CustomerService(CustomerRepository repo) {
        this.repo = repo;
    }

    public Customer createCustomer(String name, String email, Integer creditLimit) {
        Customer c = new Customer();
        c.setName(name);
        c.setEmail(email);
        c.setCreditLimit(creditLimit);
        c.setVersion(0L);
        c.setCreatedAt(Instant.now());
        c.setUpdatedAt(Instant.now());
        return repo.save(c);
    }

    /**
     * Update credit limit with an optimistic concurrency check using expectedVersion
     */
    public Customer updateLimit(Long customerId, Integer newLimit, Long expectedVersion) {
        Customer c = repo.findById(customerId)
                .orElseThrow(() -> new IllegalStateException("Customer not found: " + customerId));

        if (expectedVersion != null && !expectedVersion.equals(c.getVersion())) {
            throw new IllegalStateException("Stale data: expected version " +
                    expectedVersion + " but actual is " + c.getVersion());
        }

        c.setCreditLimit(newLimit);
        c.setVersion(c.getVersion() + 1);   // manually bump version
        c.setUpdatedAt(Instant.now());

        return repo.save(c);
    }
}