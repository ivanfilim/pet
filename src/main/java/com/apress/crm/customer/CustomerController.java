package com.apress.crm.customer;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.UUID;

import static java.util.Objects.requireNonNull;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private static final String DEFAULT_GREETING = "Hello, User! Welcome to our CRM";

    @Nullable private final MessageSource messageSource;
    @Nonnull private final ICustomerRepository repository;
    @Nullable private final CrmProperties crmProperties;

    public CustomerController(@Nullable MessageSource messageSource,
                              @Nonnull ICustomerRepository repository,
                              @Nullable CrmProperties crmProperties) {
        this.messageSource = messageSource;
        this.repository = requireNonNull(repository);
        this.crmProperties = crmProperties;
    }

    @GetMapping
    public Iterable<Customer> findAll() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Customer findById(@PathVariable UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer Not Found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Customer save(@Valid @RequestBody Customer customer) {
        return repository.save(customer);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable UUID id) {
        repository.deleteById(id);
    }

    @GetMapping("/greet/{name}")
    public String greet(@PathVariable String name) {
        if (messageSource != null) {
            Locale locale = LocaleContextHolder.getLocale();
            return messageSource.getMessage("welcome.message", new Object[]{name}, locale);
        } else {
            return DEFAULT_GREETING;
        }
    }

    @GetMapping("/welcome")
    public String welcome() {
        if (crmProperties != null) {
            return crmProperties.welcomeMessage();
        } else {
            return DEFAULT_GREETING;
        }
    }

}
