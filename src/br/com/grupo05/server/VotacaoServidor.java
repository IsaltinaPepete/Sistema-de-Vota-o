package br.com.grupo05.server;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import br.com.grupo05.database.DatabaseConnection;
import br.com.grupo05.util.Votacao;
import br.com.grupo05.util.VotacaoServant;

public class VotacaoServidor {

	public static void main(String[] args) {

		Registry registry;
		Votacao votacao;

		try {
			DatabaseConnection.testConnection();
			registry = LocateRegistry.createRegistry(8080);
			votacao = new VotacaoServant();
			registry.rebind("localhost/Votacao", votacao);
			System.out.println("Servidor de votação iniciado na porta 8080");

		} catch (Exception e) {
			System.err.println("Erro no servidor: " + e.getMessage());
			e.printStackTrace();
		}

	}

}
