package com.gojoego.portfolio;

import jakarta.persistence.EntityManager;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("db")
class PostgreSqlIT {

    @Container
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("DB_URL", postgres::getJdbcUrl);
        registry.add("DB_USERNAME", postgres::getUsername);
        registry.add("DB_PASSWORD", postgres::getPassword);
    }

    @Test
    void flywayAppliedTestMigration(@Autowired Flyway flyway) {
        flyway.validate();
        assertThat(flyway.info().applied()).extracting(info -> info.getScript())
                .contains("V0__verify_flyway.sql");
    }

    @Test
    void jpaRollsBackPostgresChanges(@Autowired TransactionTemplate transactions,
                                     @Autowired EntityManager entityManager) {
        transactions.executeWithoutResult(status -> {
            assertThat(entityManager.createNativeQuery("select current_database()").getSingleResult())
                    .isEqualTo(postgres.getDatabaseName());
            entityManager.createNativeQuery("create table rollback_probe (id integer)").executeUpdate();
            status.setRollbackOnly();
        });

        transactions.executeWithoutResult(status ->
                assertThat(entityManager.createNativeQuery("select to_regclass('rollback_probe') is null")
                        .getSingleResult()).isEqualTo(true));
    }
}
