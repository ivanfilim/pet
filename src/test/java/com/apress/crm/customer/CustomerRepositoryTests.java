package com.apress.crm.customer;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.JdbcTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest
@Import(JdbcClientCustomerRepository.class)
public class CustomerRepositoryTests {

    @Autowired
    private JdbcClientCustomerRepository repository;

    @Test
    void shouldPersistAndRetrieveCustomer() {
        Customer customer = new Customer("John Doe", "john@test.com", "123-456");
        repository.save(customer);
        Customer found = repository.findById(customer.id());
        assertThat(found).isNotNull();
        assertThat(found.email()).isEqualTo("john@test.com");
    }
}
