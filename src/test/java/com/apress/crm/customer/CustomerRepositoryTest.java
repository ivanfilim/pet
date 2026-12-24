package com.apress.crm.customer;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:customer_repo_test")
@Transactional
public class CustomerRepositoryTest {

    @Autowired
    private ICustomerRepository repository;

    @Test
    void shouldSaveAndFindCustomer() {
        Customer customer = new Customer(null, "John Doe", "john.doe@example.com", "111-222");
        Customer saved = repository.save(customer);

        assertThat(saved.id()).isNotNull();

        Optional<Customer> found = repository.findById(saved.id());
        assertThat(found).isPresent();
        assertThat(found.get().name()).isEqualTo("John Doe");
    }

    @Test
    void shouldFindAllCustomers() {
        repository.save(new Customer(null, "User 1", "user1@example.com", "111"));
        repository.save(new Customer(null, "User 2", "user2@example.com", "222"));

        Iterable<Customer> all = repository.findAll();
        assertThat(all).hasSizeGreaterThanOrEqualTo(2);
    }

    @Test
    void shouldDeleteCustomer() {
        Customer saved = repository.save(
                new Customer(null, "To Delete", "deelte@example.com", "000")
        );
        UUID id = saved.id();

        repository.deleteById(id);

        assertThat(repository.findById(id)).isEmpty();
    }

    @Test
    void shouldFindByName() {
        repository.save(
                new Customer(null, "Felipe", "felipe@example.com", "123")
        );
        List<Customer> result = repository.findByName("Felipe");
        assertThat(result).isNotEmpty();
        assertThat(result.getFirst().name()).isEqualTo("Felipe");
    }

    @Test
    void shouldFindByEmailEndingWith() {
        repository.save(
                new Customer(null, "Josh", "josh@spring.io", "123")
        );
        List<Customer> result = repository.findByEmailEndingWith("spring.io");
        assertThat(result).isNotEmpty();
        assertThat(result.getFirst().name()).isEqualTo("Josh");
    }
}
