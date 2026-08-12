package com.bash.kudishieldcore.ledger;


import com.bash.kudishieldcore.TestKudishieldCoreApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestKudishieldCoreApplication.class)
class FlywayMigrationIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void flywayCreatesAllExpectedTables() {
        Integer tableCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables " +
                        "WHERE table_schema = 'public' AND table_name IN " +
                        "('accounts', 'journal_entries', 'ledger_entries', 'audit_logs')",
                Integer.class
        );

        assertThat(tableCount).isEqualTo(4);
    }

    @Test
    void flywaySchemaHistoryShowsTheMigrationSucceeded(){
        Boolean success = jdbcTemplate.queryForObject(
                "SELECT success FROM flyway_schema_history WHERE version = '1'",
                Boolean.class
        );

        assertThat(success).isTrue();
    }

}
