package br.com.grupo05.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import br.com.grupo05.model.Candidato;

public class CandidatoDAO {

	public List<Candidato> listarTodos() throws SQLException {
		
		List<Candidato> candidatos = new ArrayList<>();
		String sql = "SELECT id, nome, numero FROM candidatos ORDER BY nome";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql);
				ResultSet rs = stmt.executeQuery()) {

			while (rs.next()) {
				String nome = rs.getString("nome");
				int numero = rs.getInt("numero");
				candidatos.add(new Candidato(nome, numero));
			}
		}

		return candidatos;
	}

	public Candidato buscarPorNumero(int numero) throws SQLException {
		
		String sql = "SELECT id, nome, numero FROM candidatos WHERE numero = ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, numero);
			
			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					String nome = rs.getString("nome");
					return new Candidato(nome, numero);
				}
			}
		}

		return null;
	}

	public int buscarIdPorNumero(int numero) throws SQLException {
		
		String sql = "SELECT id FROM candidatos WHERE numero = ?";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, numero);
			
			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					return rs.getInt("id");
				}
			}
		}

		return -1;
	}

	public void inserir(Candidato candidato) throws SQLException {
		
		String sql = "INSERT INTO candidatos (nome, numero) VALUES (?, ?)";

		try (Connection conn = DatabaseConnection.getConnection();
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setString(1, candidato.getNome());
			stmt.setInt(2, candidato.getNumero());
			stmt.executeUpdate();
		}
	}
}

