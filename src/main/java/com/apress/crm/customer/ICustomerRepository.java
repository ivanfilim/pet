package com.apress.crm.customer;

import org.springframework.data.repository.ListCrudRepository;

import java.util.List;
import java.util.UUID;

public interface ICustomerRepository extends ListCrudRepository<Customer, UUID> {
    List<Customer> findByEmail(String email);

    List<Customer> findByName(String name);

    List<Customer> findByEmailEndingWith(String domain);
}
