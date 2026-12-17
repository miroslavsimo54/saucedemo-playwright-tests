
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

public class DatabaseConnection {

    private static final String DB_URL = "jdbc:sqlite:qa_test_data.db";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static Map<String, String> getProducts() throws SQLException {
        Map<String, String> products = new LinkedHashMap<>();

        String query = "SELECT product_name, image_path FROM products"; //Query

        try (Connection connection = connect();
             Statement statement = connection.createStatement(); //Statement is used to execute SQL queries
             ResultSet resultSet = statement.executeQuery(query)) { //ResultSet stores the data returned by executed query

            while (resultSet.next()) {
                String productName = resultSet.getString("product_name");
                String imagePath = resultSet.getString("image_path");

                products.put(productName, imagePath);
            }
        }

        return products;
    }
}
