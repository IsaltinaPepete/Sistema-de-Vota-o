package br.com.grupo05.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

	private static final String URL = "jdbc:mysql://localhost:3306/sistema_votacao";
	private static final String USER = "root";
	private static final String PASSWORD = "";

	private static Connection connection;

	public static Connection getConnection() throws SQLException {
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
			
			if (connection == null || connection.isClosed()) {
				connection = DriverManager.getConnection(URL, USER, PASSWORD);
				System.out.println("Conexão com banco de dados estabelecida: " + connection);
			}
			
			return connection;
			
		} catch (ClassNotFoundException e) {
			throw new SQLException("Driver MySQL não encontrado: " + e.getMessage());
		} catch (SQLException e) {
			throw e;
		}
	}

	public static void closeConnection() {
		try {
			if (connection != null && !connection.isClosed()) {
				connection.close();
			}
		} catch (SQLException e) {
			System.err.println("Erro ao fechar conexão: " + e.getMessage());
		}
	}

	public static void testConnection() {
		try {
			Connection conn = getConnection();
			if (conn != null && !conn.isClosed()) {
				System.out.println("Conexão com banco de dados estabelecida");
			}
		} catch (SQLException e) {
			System.err.println("Falha na conexão com banco de dados: " + e.getMessage());
		}
	}
}