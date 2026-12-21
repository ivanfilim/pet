package com.apress.crm.customer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;
import java.util.UUID;

public class CustomerRepository implements Repository<Customer, UUID> {

    private static final Logger log = LoggerFactory.getLogger(CustomerRepository.class);

    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<Customer> rowMapper = new CustomerRowMapper();

    public CustomerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Iterable<Customer> findAll() {
        return jdbcTemplate.query("SELECT * FROM customer", rowMapper);
    }

    @Override
    public Customer findById(UUID id) {
        final String sql = "SELECT * FROM customer WHERE id = ?";
        final List<Customer> result = jdbcTemplate.query(sql, rowMapper, id);
        return result.stream().findFirst().orElse(null);
    }

    @Override
    public Customer save(final Customer entity) {
        log.debug("Saving customer: {}", entity.name());
        if (entity.id() == null) {
            // If ID is null, generate one. Records are immutable, so we create a new instance.
            Customer newCustomer = new Customer(entity.name(), entity.email(), entity.phone());
            create(newCustomer);
            return newCustomer;
        }

        // If ID exists, check if it's an update
        if (findById(entity.id()) != null) {
            update(entity);
            return entity;
        }

        // ID exists but record in the database doesn't, so create it (e.g. predefined UUID)
        create(entity);
        return entity;
    }

    private void create(Customer customer) {
        final String sql = "INSERT INTO customer (id, name, email, phone) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql, customer.id(), customer.name(), customer.email(), customer.phone());
    }

    private void update(Customer customer) {
        final String sql = "UPDATE customer SET name = ?, email = ?, phone = ? WHERE id = ?";
        jdbcTemplate.update(sql, customer.name(), customer.email(), customer.phone(), customer.id());
    }

    @Override
    public void deleteById(UUID id) {
        jdbcTemplate.update("DELETE FROM customer WHERE id = ?", id);
    }
}