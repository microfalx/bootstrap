package net.microfalx.bootstrap.jdbc.jpa;

import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;

@DataJpaTest
@EnableJpaRepositories(basePackageClasses = TestEntityRepository.class)
@EntityScan(basePackageClasses = TestEntity.class)
@ContextConfiguration(classes = {TestEntityRepository.class})
@TestPropertySource(properties = "spring.flyway.enabled=false")
@AutoConfigureTestDatabase
public abstract class AbstractJpaTestCase {
}
