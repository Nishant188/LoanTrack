package com.loantrack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "LOANTRACK_DB_INTEGRATION", matches = "true")
class PostgresConnectionIntegrationTest {

	@Autowired
	private DataSource dataSource;

	@Autowired
	private Environment environment;

	@Test
	void connectsToLoanTrackUsingConfiguredHibernateValidationMode() throws SQLException {
		assertEquals("validate", environment.getProperty("spring.jpa.hibernate.ddl-auto"));

		try (Connection connection = dataSource.getConnection()) {
			assertTrue(connection.isValid(2));
			assertEquals("PostgreSQL", connection.getMetaData().getDatabaseProductName());

			try (Statement statement = connection.createStatement();
					ResultSet resultSet = statement.executeQuery("SELECT current_database(), current_user")) {
				assertTrue(resultSet.next());
				assertEquals("loantrack", resultSet.getString(1));
				assertEquals("loantrack_app", resultSet.getString(2));
			}

			String tableCountSql = """
					SELECT COUNT(*)
					FROM information_schema.tables
					WHERE table_schema = 'public'
					  AND table_name IN ('loan', 'payment')
					""";
			try (Statement tablesStatement = connection.createStatement();
					ResultSet tablesResultSet = tablesStatement.executeQuery(tableCountSql)) {
				assertTrue(tablesResultSet.next());
				assertEquals(2, tablesResultSet.getInt(1));
			}
		}
	}
}
