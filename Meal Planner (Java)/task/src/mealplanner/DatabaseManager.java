package mealplanner;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseManager {
    private static final String URL = "jdbc:postgresql://localhost:5432/meals_db";
    private static final Properties PROPS = new Properties();

    static {
        PROPS.setProperty("user", "postgres");
        PROPS.setProperty("password", "1111");
    }

    public DatabaseManager() {
        createTablesIfNotExist();
    }


    public Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, PROPS);
    }

    private void createTablesIfNotExist() {
        try (Connection conn = connect();
        Statement stmt = conn.createStatement()) {

            String createMealsTable = """
                    
                    CREATE TABLE IF NOT EXISTS meals (
                     meal_id SERIAL PRIMARY KEY,
                     category VARCHAR(50) NOT NULL,
                     meal VARCHAR(255) NOT NULL
                     )
                    """;

            String createIngredientsTable = """
                    CREATE TABLE IF NOT EXISTS ingredients (
                    ingredient_id SERIAL PRIMARY KEY,
                    meal_id INTEGER REFERENCES meals(meal_id) ON DELETE CASCADE,
                    ingredient VARCHAR(255) NOT NULL
                    )
                    """;

            stmt.executeUpdate(createMealsTable);
            stmt.executeUpdate(createIngredientsTable);
        } catch (SQLException e) {
            throw new RuntimeException("Database initialization failed", e);
        }
    }

}
