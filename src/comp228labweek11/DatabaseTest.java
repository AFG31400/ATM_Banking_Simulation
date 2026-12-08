package comp228labweek11;
import java.sql.Connection;
import java.sql.SQLException;

import dao.DatabaseConnection;

public class DatabaseTest {

	public static void main(String[] args) {
		
		Connection connection; 
			
			try {
				connection = DatabaseConnection.getConnection();
				System.out.println("Connected successfully to ATM's database");
				
				connection.close();//closes a connection when u proceed forward in the atm 
				//and opens a new connection each time u advance: open connection when start
				//for checking credentials, code closes that connection and opens a new one
				//when u proceed to main interface and etc
				
			} catch (SQLException e) {
				System.out.println("Connection failed");
				e.printStackTrace();
				
			}
		}

	}


