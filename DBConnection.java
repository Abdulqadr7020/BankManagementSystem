import java.sql.Connection;
import java.sql.DriverManager;

class DBConnection {

    static Connection getConnection() {

        Connection con = null;

        try {
            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/bank_db",
                    "root",
                    "root123"
            );
        } catch (Exception e) {
            System.out.println("Database connection failed");
        }

        return con;
    }
}