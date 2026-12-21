package com.apress.crm.customer;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Locale;
import java.util.UUID;

import static java.util.Objects.requireNonNull;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private static final String DEFAULT_GREETING = "Hello, User! Welcome to our CRM";

    @Nullable private final MessageSource messageSource;
    @Nonnull private final Repository<Customer, UUID> repository;
    @Nullable private final CrmProperties crmProperties;

    public CustomerController(@Nullable MessageSource messageSource,
                              @Nonnull Repository<Customer, UUID> repository,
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
    public ResponseEntity<Customer> findById(@PathVariable UUID id) {
        Customer customer = repository.findById(id);
        return customer != null ? ResponseEntity.ok(customer) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<Customer> create(@Valid @RequestBody Customer customer) {
        Customer saved = repository.save(customer);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.id())
                .toUri();
        return ResponseEntity.created(location).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Customer> update(@PathVariable UUID id,
                                           @Valid @RequestBody Customer customer) {
        Customer existing = repository.findById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        Customer toUpdate = new Customer(id, customer.name(), customer.email(), customer.phone());
        repository.save(toUpdate);
        return ResponseEntity.ok(toUpdate);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        if (repository.findById(id) == null) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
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
