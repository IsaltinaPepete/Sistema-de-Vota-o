package br.com.grupo05.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class VotoDAO {

	public boolean registrarVoto(int eleitorId, int candidatoId) throws SQLException {
		
		String sql = "INSERT INTO votos (eleitor_id, candidato_id) VALUES (?, ?)";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, eleitorId);
			stmt.setInt(2, candidatoId);
			
			int rows = stmt.executeUpdate();
			return rows > 0;
		}
	}

	public int contarVotosPorEleitor(int eleitorId) throws SQLException {
        
		String sql = "SELECT COUNT(*) as total FROM votos WHERE eleitor_id = ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, eleitorId);
            
			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					return rs.getInt("total");
				}
			}
		}

		return 0;
	}

	public Integer buscarCandidatoPorEleitor(int eleitorId) throws SQLException {
		String sql = "SELECT candidato_id FROM votos WHERE eleitor_id = ? LIMIT 1";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, eleitorId);

			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					return rs.getInt("candidato_id");
				}
			}
		}

		return null;
	}

	public boolean atualizarVoto(int eleitorId, int candidatoId) throws SQLException {
		String sql = "UPDATE votos SET candidato_id = ? WHERE eleitor_id = ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, candidatoId);
			stmt.setInt(2, eleitorId);

			int rows = stmt.executeUpdate();
			return rows > 0;
		}
	}

	public Map<Integer, Integer> contarVotosPorCandidato() throws SQLException {
		
		Map<Integer, Integer> resultado = new HashMap<>();
		
		String sql = "SELECT c.numero, COUNT(v.id) as total " +
					 "FROM candidatos c " +
					 "LEFT JOIN votos v ON c.id = v.candidato_id " +
					 "GROUP BY c.id, c.numero " +
					 "ORDER BY c.nome";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql);
				ResultSet rs = stmt.executeQuery()) {

			while (rs.next()) {
				int numero = rs.getInt("numero");
				int total = rs.getInt("total");
				resultado.put(numero, total);
			}
		}

		return resultado;
	}
}

