package com.halukkilincer.userapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class FlywayMigrationIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void applyInitialMigrationToH2() {
        Integer successfulMigrations = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM \"flyway_schema_history\" "
                        + "WHERE \"version\" = '1' AND \"success\" = true",
                Integer.class);
        Integer usersTable = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables "
                        + "WHERE table_schema = 'PUBLIC' AND table_name = 'USERS'",
                Integer.class);

        assertEquals(1, successfulMigrations);
        assertEquals(1, usersTable);
    }

    @Test
    void enforceMigratedEmailUniquenessInH2() {
        jdbcTemplate.update("""
                INSERT INTO users (name, email, created_at, updated_at)
                VALUES ('First', 'schema@example.com', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """);

        assertThrows(DataIntegrityViolationException.class, () -> jdbcTemplate.update("""
                INSERT INTO users (name, email, created_at, updated_at)
                VALUES ('Second', 'schema@example.com', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """));
    }
}
