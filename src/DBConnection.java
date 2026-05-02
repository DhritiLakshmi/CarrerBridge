
import java.sql.*;

public class DBConnection {

    public static Connection getConnection() {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");

            Connection con = DriverManager.getConnection(
    "jdbc:oracle:thin:@//localhost:1521/XEPDB1",
    "careerbridge_dhriti",
    "dhriti2007b"
);

            return con;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}