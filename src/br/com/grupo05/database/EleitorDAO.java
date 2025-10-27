package br.com.grupo05.database;

import br.com.grupo05.model.Eleitor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EleitorDAO {

	public int buscarOuCriarEleitor(Eleitor eleitor) throws SQLException {
		
		int eleitorId = buscarIdPorIdentificador(eleitor.getId());

		if (eleitorId == -1) {
			eleitorId = inserir(eleitor);
		}

		return eleitorId;
	}

	public int buscarIdPorIdentificador(String identificador) throws SQLException {
		
		String sql = "SELECT id FROM eleitores WHERE identificador = ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setString(1, identificador);
			
			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					return rs.getInt("id");
				}
			}
		}

		return -1;
	}

	public int inserir(Eleitor eleitor) throws SQLException {

	String sql = "INSERT INTO eleitores (identificador, nome_completo) VALUES (?, ?)";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

			stmt.setString(1, eleitor.getId());
			stmt.setString(2, eleitor.getFullName());
			stmt.executeUpdate();

			try (ResultSet rs = stmt.getGeneratedKeys()) {
				if (rs.next()) {
					return rs.getInt(1);
				}
			}
		}

		return -1;
	}
}

