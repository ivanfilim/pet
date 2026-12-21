package com.apress.crm.customer;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.SerializationFeature;

import java.util.UUID;

@Configuration
public class CustomerConfiguration {

    @Bean
    public CustomerRepository customerRepository(JdbcTemplate jdbcTemplate) {
        return new CustomerRepository(jdbcTemplate);
    }

    @Bean
    JsonMapperBuilderCustomizer jsonCustomizer() {
        return builder -> builder.enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Bean
//    @Profile("!prod")
    ApplicationListener<ApplicationReadyEvent> customerAppReady(Repository<Customer, UUID> customerRepository) {
        return _ -> {
            if (!customerRepository.findAll().iterator().hasNext()) {
                customerRepository.save(new Customer("John", "john@example.com", "1-800-PHONE"));
                customerRepository.save(new Customer("Jane", "jane@example.com", "1-800-PHONE"));
                customerRepository.save(new Customer("Jack", "jack@example.com", "1-800-PHONE"));
            }
            customerRepository.findAll().forEach(System.out::println);
        };
    }

}
