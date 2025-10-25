package br.com.grupo05.util;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import br.com.grupo05.database.CandidatoDAO;
import br.com.grupo05.database.EleitorDAO;
import br.com.grupo05.database.VotoDAO;
import br.com.grupo05.model.Candidato;
import br.com.grupo05.model.Eleitor;

public class VotacaoServant extends UnicastRemoteObject implements Votacao {

	private static final long serialVersionUID = 1L;
	private int quantidadeMaximaVoto = 1;

	private CandidatoDAO candidatoDAO;
	private EleitorDAO eleitorDAO;
	private VotoDAO votoDAO;

	public VotacaoServant() throws RemoteException {
		super();
		this.candidatoDAO = new CandidatoDAO();
		this.eleitorDAO = new EleitorDAO();
		this.votoDAO = new VotoDAO();
	}

	@Override
	public List<Candidato> getCandidatos() throws RemoteException {

		try {
			return candidatoDAO.listarTodos();
		} catch (SQLException e) {
			throw new RemoteException("Erro ao buscar candidatos: " + e.getMessage());
		}
	}

	@Override
	public boolean setVoto(Eleitor eleitor, Candidato candidato) throws RemoteException {

		try {

			if (isEleitor(eleitor)) {

				int eleitorId = eleitorDAO.buscarOuCriarEleitor(eleitor);
				int candidatoId = candidatoDAO.buscarIdPorNumero(candidato.getNumero());

				if (candidatoId == -1) {
					return false;
				}

				return votoDAO.registrarVoto(eleitorId, candidatoId);
			}

			return false;

		} catch (SQLException e) {
			throw new RemoteException("Erro ao registrar voto: " + e.getMessage());
		}
	}

	@Override
	public String getResultadoVotacao() throws RemoteException {

		try {
			return contabilizarVoto();
		} catch (SQLException e) {
			throw new RemoteException("Erro ao obter resultado da votação: " + e.getMessage());
		}
	}

	@Override
	public boolean isEleitor(Eleitor eleitor) throws RemoteException {

		try {

			int eleitorId = eleitorDAO.buscarOuCriarEleitor(eleitor);
			int quantidadeDeVotos = votoDAO.contarVotosPorEleitor(eleitorId);

			if (quantidadeDeVotos < quantidadeMaximaVoto) {
				return true;
			}

			return false;

		} catch (SQLException e) {
			throw new RemoteException("Erro ao verificar eleitor: " + e.getMessage());
		}
	}

	private String contabilizarVoto() throws SQLException {

		StringBuilder apuracao = new StringBuilder();
		
		List<Candidato> candidatos = candidatoDAO.listarTodos();
		Map<Integer, Integer> votosPorCandidato = votoDAO.contarVotosPorCandidato();

		for (Candidato c : candidatos) {
			
			int votos = votosPorCandidato.getOrDefault(c.getNumero(), 0);
			
			apuracao.append("[ Candidato: " + c.getNome() + " ], [ Número:  " + c.getNumero() + " ], [ Votos: "
					+ votos + " ]\n");
		}

		return apuracao.toString();
	}
}
