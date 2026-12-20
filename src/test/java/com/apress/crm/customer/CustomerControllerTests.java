package com.apress.crm.customer;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

public class CustomerControllerTests {
    private final RestTestClient client = RestTestClient.bindToController(
            new CustomerController(null, new CustomerRepository(), null)
    ).build();

    @Test
    void shouldReturnAllCustomers() {
        client.get().uri("/api/v1/customers")
                .exchange()
                .expectStatus().isOk()
                .expectBody(Customer[].class)
                .value(customers -> assertThat(customers).isEmpty());
    }
}
