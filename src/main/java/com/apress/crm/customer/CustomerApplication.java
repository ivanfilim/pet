package com.apress.crm.customer;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@ConfigurationPropertiesScan
@SpringBootApplication
public class CustomerApplication {

	static void main(String[] args) {
		new SpringApplicationBuilder(CustomerApplication.class)
				.logStartupInfo(true)
				.run(args);
	}

}
