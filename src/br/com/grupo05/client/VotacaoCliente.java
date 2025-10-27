package br.com.grupo05.client;

import java.net.InetAddress;
import java.rmi.AccessException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;
import java.util.Scanner;

import br.com.grupo05.model.Candidato;
import br.com.grupo05.model.Eleitor;
import br.com.grupo05.util.Votacao;

public class VotacaoCliente {

	public static void main(String[] args) {

		Votacao votacao;
		Eleitor eleitor;
		Candidato candidato;
		List<Candidato> candidatos;
		String ipDaMaquina;
		Registry registry;
		String ipServidor;
		Scanner teclado = null;

		// Solicita IP do servidor via argumento de linha de comando
		if (args.length > 0) {
			ipServidor = args[0];
		} else {
			System.out.println("ERRO: É necessário fornecer o IP do servidor!");
			System.out.println("Uso: java VotacaoCliente <IP_DO_SERVIDOR>");
			System.out.println("Exemplo: java VotacaoCliente 192.168.1.100");
			return;
		}

		System.out.println("Conectando ao servidor em: " + ipServidor + ":8080");

		try {

			registry = LocateRegistry.getRegistry(ipServidor, 8080);

			votacao = (Votacao) registry.lookup("Votacao");

			ipDaMaquina = InetAddress.getLocalHost().getHostAddress();
			eleitor = new Eleitor(ipDaMaquina);

			if (votacao.isEleitor(eleitor)) {

				candidatos = votacao.getCandidatos();

				listarCandidatos(candidatos);

				teclado = new Scanner(System.in);

				while (true) {

					int voto;

					while (true) {

						System.out.println("Digite o número do candidato para realizar sua votação:");

						String v = teclado.next();

						if (isNumero(v)) {

							voto = Integer.parseInt(v);
							break;

						} else {

							System.out.println("Somente número sem ponto ou vírgula!!!\n");

						}

					}

					candidato = verificarCandidato(voto, votacao.getCandidatos());

					if (candidato != null) {

						if (votacao.setVoto(eleitor, candidato)) {

							System.out.println("\nVoto realizado com sucesso!!!\n");
							System.out.println("Resultado da votação:");
							System.out.println(votacao.getResultadoVotacao());

							System.out.println("Você já realizou sua votação!");
							break;

						} else {

							System.err.println("Aconteceu algum problema!!! Tente novamente.");

						}

					} else {

						System.out.println("\nCandidato não existe, tente novamente!!!\n");

					}
				}

			} else {

				System.out.println("Você já realizou sua votação, atingiu o limite de votos!!!");

			}

		} catch (AccessException e) {

			System.out.println("Erro de Acesso" + e.getMessage());

		} catch (RemoteException e) {

			System.err.println(e.getMessage());

		} catch (NotBoundException e) {

			System.err.println("Erro de Not Bound." + e.getMessage());

		} catch (Exception e) {

			System.err.println("Error - Client: " + e.getMessage());

		} finally {
			
			if (teclado != null) {
				teclado.close();
			}
		}

	}

	private static boolean isNumero(String v) {

		for (int i = 0; i < v.length(); i++) {
			if (!Character.isDigit(v.charAt(i))) {
				return false;
			}
		}

		return true;
	}

	private static Candidato verificarCandidato(int voto, List<Candidato> candidatos) {

		for (Candidato c : candidatos) {

			if (c.getNumero() == voto) {

				return c;

			}

		}

		return null;
	}

	private static void listarCandidatos(List<Candidato> candidatos) {

		System.out.println("************************************\n");
		System.out.println("*********    Candidatos    **********\n");

		for (Candidato c : candidatos) {

			System.out.println(
					"[ Candidato: " + c.getNome() + " ] --------------------------- [ Número: " + c.getNumero() + " ]");

		}

		System.out.println("\n************************************");

	}

}