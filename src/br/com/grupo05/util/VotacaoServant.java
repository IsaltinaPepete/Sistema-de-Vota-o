package br.com.grupo05.util;

import br.com.grupo05.database.CandidatoDAO;
import br.com.grupo05.database.EleitorDAO;
import br.com.grupo05.database.VotoDAO;
import br.com.grupo05.model.Candidato;
import br.com.grupo05.model.Eleitor;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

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

			int eleitorId = eleitorDAO.buscarOuCriarEleitor(eleitor);
			int candidatoId = candidatoDAO.buscarIdPorNumero(candidato.getNumero());

			if (candidatoId == -1) {
				return false;
			}

			// prevenir voto em si mesmo (quando eleitor também for candidato)
			if (eleitor.getFullName() != null && eleitor.getFullName().trim().length() > 0) {
				String nomeEleitor = eleitor.getFullName().trim().toLowerCase();
				String nomeCandidato = candidato.getNome() != null ? candidato.getNome().trim().toLowerCase() : "";
				if (!nomeEleitor.isEmpty() && nomeEleitor.equals(nomeCandidato)) {
					throw new RemoteException("Não é permitido votar em si mesmo.");
				}
			}

			// verificar se já existe voto do eleitor
			Integer votoAtual = votoDAO.buscarCandidatoPorEleitor(eleitorId);

			if (votoAtual == null) {
				// ainda não votou - registra
				return votoDAO.registrarVoto(eleitorId, candidatoId);
			} else {
				// já votou
				if (votoAtual == candidatoId) {
					// tentanto votar novamente no mesmo candidato -> exceção
					throw new RemoteException("Eleitor já votou neste candidato.");
				} else {
					// alteração de voto permitida: atualiza para novo candidato
					return votoDAO.atualizarVoto(eleitorId, candidatoId);
				}
			}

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

	@Override
	public boolean registrarCandidato(Candidato candidato) throws RemoteException {

		try {
			candidatoDAO.inserir(candidato);
			return true;
		} catch (SQLException e) {
			throw new RemoteException("Erro ao registrar candidato: " + e.getMessage());
		}
	}

	@Override
	public int registrarEleitor(Eleitor eleitor) throws RemoteException {

		try {
			int existing = eleitorDAO.buscarIdPorIdentificador(eleitor.getId());
			if (existing != -1) {
				return existing;
			}
			return eleitorDAO.inserir(eleitor);
		} catch (SQLException e) {
			throw new RemoteException("Erro ao registrar eleitor: " + e.getMessage());
		}
	}

	@Override
	public boolean atualizarVoto(Eleitor eleitor, Candidato candidato) throws RemoteException {

		try {
			int eleitorId = eleitorDAO.buscarOuCriarEleitor(eleitor);
			int candidatoId = candidatoDAO.buscarIdPorNumero(candidato.getNumero());
			if (candidatoId == -1) {
				return false;
			}
			return votoDAO.atualizarVoto(eleitorId, candidatoId);
		} catch (SQLException e) {
			throw new RemoteException("Erro ao atualizar voto: " + e.getMessage());
		}
	}

	@Override
	public boolean isVotandoSegundaVez(Eleitor eleitor) throws RemoteException {

		try {
			int eleitorId = eleitorDAO.buscarOuCriarEleitor(eleitor);
			int total = votoDAO.contarVotosPorEleitor(eleitorId);
			return total > 0;
		} catch (SQLException e) {
			throw new RemoteException("Erro ao verificar se eleitor já votou: " + e.getMessage());
		}
	}

	@Override
	public boolean isVotandoEmSiMesmo(Eleitor eleitor, Candidato candidato) throws RemoteException {

		if (eleitor.getFullName() == null || eleitor.getFullName().trim().isEmpty() || candidato.getNome() == null)
			return false;

		String nomeEleitor = eleitor.getFullName().trim().toLowerCase();
		String nomeCandidato = candidato.getNome().trim().toLowerCase();

		return nomeEleitor.equals(nomeCandidato);
	}

	@Override
	public String obterIdentificadorEleitor(Eleitor eleitor) throws RemoteException {
		return eleitor.getId();
	}

	@Override
	public int obterIdEleitorDb(Eleitor eleitor) throws RemoteException {
		try {
			return eleitorDAO.buscarOuCriarEleitor(eleitor);
		} catch (SQLException e) {
			throw new RemoteException("Erro ao obter id do eleitor: " + e.getMessage());
		}
	}

	@Override
	public Map<Integer, Integer> getVotosPorCandidato() throws RemoteException {
		try {
			return votoDAO.contarVotosPorCandidato();
		} catch (SQLException e) {
			throw new RemoteException("Erro ao obter votos por candidato: " + e.getMessage());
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
