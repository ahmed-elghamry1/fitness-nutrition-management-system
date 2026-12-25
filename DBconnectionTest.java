import java.sql.SQLException;

public class DBconnectionTest {
    public static void main(String[] args) throws java.sql.SQLException
    {
        try(var connection = DBConnection.getConnection())
        {
            System.out.println(connection.getCatalog());
            String sql = "SELECT DB_NAME () AS dbName , fullName from dbo.Users where email = 'youssef@test.com'";
            try(var stmt = connection.createStatement(); var result = stmt.executeQuery(sql))
            {
                if(result.next())
                {
                    System.out.println(result.getString("dbName") + " | " + result.getString("fullName"));
                }
                else
                {
                    System.out.println("Test user not found");

                }


            }
        }
    }
}
