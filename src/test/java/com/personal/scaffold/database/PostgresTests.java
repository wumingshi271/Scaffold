package com.personal.scaffold.database;

import com.alibaba.druid.pool.DruidDataSource;
import org.junit.jupiter.api.Test;
import org.postgresql.util.PSQLException;
import org.postgresql.util.PGobject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PostgresTests {
    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private Map<String, DataSource> dataSources;

    @Autowired
    private VectorTestMapper vectors;

    @Test
    void usesExpectedVersionsAndOneDruidBusinessPool() {
        assertThat(dataSources).hasSize(1);
        assertThat(dataSources.values().iterator().next()).isInstanceOf(DruidDataSource.class);
        assertThat(jdbc.queryForObject("SELECT current_user", String.class)).isEqualTo("scaffold_app");
        assertThat(jdbc.queryForObject("SELECT current_setting('server_version_num')::int", Integer.class))
                .isBetween(170012, 179999);
        assertThat(jdbc.queryForObject("SELECT extversion FROM pg_extension WHERE extname = 'vector'", String.class))
                .isEqualTo("0.8.7");
    }

    @Test
    void businessRoleCannotCreateTablesInApplicationSchema() {
        assertThat(jdbc.queryForObject("SELECT has_schema_privilege(current_user, 'public', 'CREATE')", Boolean.class))
                .isFalse();
        assertThatThrownBy(() -> jdbc.execute("CREATE TABLE public.permission_probe (id integer)"))
                .isInstanceOf(DataAccessException.class)
                .rootCause()
                .isInstanceOfSatisfying(PSQLException.class, error -> assertThat(error.getSQLState()).isEqualTo("42501"));
    }

    @Test
    void writesReadsAndRanksVectorsThroughMyBatis() throws SQLException {
        jdbc.execute("CREATE TEMP TABLE vector_test (id integer PRIMARY KEY, embedding vector(3)) ON COMMIT DROP");
        vectors.insert(1, vector("[0,1,0]"));
        vectors.insert(2, vector("[1,0,0]"));
        vectors.insert(3, vector("[1,1,0]"));

        assertThat(vectors.findEmbedding(3)).isEqualTo("[1,1,0]");
        assertThat(vectors.nearest(vector("[1,0,0]"))).containsExactly(2, 3, 1);
    }

    private PGobject vector(String value) throws SQLException {
        PGobject binding = new PGobject();
        binding.setType("vector");
        binding.setValue(value);
        return binding;
    }
}
