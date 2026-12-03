package com.boekenclub.boekenclub;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mockStatic;

@SpringBootTest(properties = {
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"spring.jpa.properties.hibernate.globally_quoted_identifiers=true",
		"spring.jpa.properties.hibernate.globally_quoted_identifiers_skip_column_definitions=true",
		"spring.flyway.enabled=false",
		"spring.liquibase.enabled=false",
		"spring.sql.init.mode=never"
})
@AutoConfigureTestDatabase
class BoekenclubApplicationTest {

	@Autowired
	private ApplicationContext applicationContext;

	@Test
	void contextLoads() {
		assertThat(applicationContext.getBean(BoekenclubApplication.class)).isNotNull();
	}

	@Test
	void mainStartsSpringApplication() {
		String[] args = {};

		try (MockedStatic<SpringApplication> springApplication = mockStatic(SpringApplication.class)) {
			BoekenclubApplication.main(args);

			springApplication.verify(() -> SpringApplication.run(BoekenclubApplication.class, args));
		}
	}
}