package com.apress.crm.customer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.util.UUID;

public class CustomerRepository implements Repository<Customer, UUID> {

    private static final Logger log = LoggerFactory.getLogger(CustomerRepository.class);

    private final JdbcClient jdbcClient;

    public CustomerRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    // Demonstrating a custom RowMapper, though Record mapping is automatic
    private final RowMapper<Customer> rowMapper = (rs, _) -> new Customer(
            UUID.fromString(rs.getString("id")),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("phone")
    );

    @Override
    public Customer save(final Customer entity) {
        UUID id = entity.id() != null ? entity.id() : UUID.randomUUID();
        Customer toSave = new Customer(id, entity.name(), entity.email(), entity.phone());
        log.debug("Saving customer: {}", entity.name());
        int updated = jdbcClient.sql("UPDATE customer SET name = ?, email = ?, phone = ? WHERE id = ?")
                .params(toSave.name(), toSave.email(), toSave.phone(), toSave.id())
                .update();
        if (updated == 0) {
            jdbcClient.sql("INSERT INTO customer (id, name, email, phone) VALUES (?, ?, ?, ?)")
                    .params(toSave.id(), toSave.name(), toSave.email(), toSave.phone())
                    .update();
        }
        return toSave;
    }

    @Override
    public Customer findById(UUID id) {
        // Using the fluent API with automatic Record mapping
        return jdbcClient.sql("SELECT * FROM customer WHERE id = :id")
                .param("id", id)
                .query(Customer.class) // Auto-maps to Record
                .optional()
                .orElse(null);
    }

    @Override
    public Iterable<Customer> findAll() {
        // Demonstrating usage of the custom RowMapper
        return jdbcClient.sql("SELECT * FROM customer")
                .query(rowMapper)
                .list();
    }

    @Override
    public void deleteById(UUID id) {
        jdbcClient.sql("DELETE FROM customer WHERE id = :id")
                .param("id", id)
                .update();
    }
}