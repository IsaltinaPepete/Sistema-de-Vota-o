package br.com.grupo05.client;

import br.com.grupo05.model.Candidato;
import br.com.grupo05.model.Eleitor;
import br.com.grupo05.util.Votacao;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.rmi.AccessException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.security.SecureRandom;
import java.util.List;
import java.util.Properties;
import java.util.Random;
import java.util.Scanner;

public class VotacaoCliente {

	private static final String PROP_FILE = ".votacao_eleitor.properties";

	public static void main(String[] args) {

		Scanner teclado;
		Votacao votacao;
		Eleitor eleitor;
		Candidato candidato;
		List<Candidato> candidatos;
		Registry registry;

		try {

			registry = LocateRegistry.getRegistry(8080);

			votacao = (Votacao) registry.lookup("localhost/Votacao");

			// carregar ou criar id/nomes persistidos
			File propFile = new File(System.getProperty("user.home"), PROP_FILE);
			Properties props = new Properties();
			String id = null;
			String fullName = null;

			if (propFile.exists()) {
				try (FileInputStream in = new FileInputStream(propFile)) {
					props.load(in);
					id = props.getProperty("id");
					fullName = props.getProperty("fullName");
				} catch (IOException e) {
					System.err.println("Aviso: não foi possível ler arquivo de configuração do eleitor: " + e.getMessage());
				}
			}

			teclado = new Scanner(System.in);

			if (id == null || fullName == null) {
				System.out.println("Bem vindo — cadastro de eleitor.");
				System.out.print("Digite seu nome completo: ");
				fullName = teclado.nextLine().trim();
				id = generateShortId();

				props.setProperty("id", id);
				props.setProperty("fullName", fullName);

				try (FileOutputStream out = new FileOutputStream(propFile)) {
					props.store(out, "Eleitor configuration");
					System.out.println("Informações salvas em: " + propFile.getAbsolutePath());
				} catch (IOException e) {
					System.err.println("Aviso: não foi possível salvar id do eleitor: " + e.getMessage());
				}
			}

			eleitor = new Eleitor(id, fullName);

			// verifica se ainda pode votar
			if (votacao.isEleitor(eleitor)) {

				candidatos = votacao.getCandidatos();

				listarCandidatos(candidatos);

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

						try {
							if (votacao.setVoto(eleitor, candidato)) {
								System.out.println("\nVoto realizado com sucesso!!!\n");
								System.out.println("Resultado da votação:");
								System.out.println(votacao.getResultadoVotacao());
								System.out.println("Você já realizou sua votação!");
								break;
							} else {
								System.err.println("Aconteceu algum problema ao registrar o voto. Tente novamente.");
							}
						} catch (RemoteException re) {
							String msg = re.getMessage() != null ? re.getMessage() : "Erro remoto";
							if (msg.contains("Não é permitido votar em si mesmo")) {
								System.err.println("Erro: tentativa de votar em si mesmo detectada. Operação cancelada.");
							} else if (msg.contains("Eleitor já votou neste candidato")) {
								System.err.println("Erro: você já tinha votado nesse candidato. Se deseja alterar, escolha outro candidato.");
							} else {
								System.err.println("Erro remoto: " + msg);
							}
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

			System.err.println("Erro remoto: " + e.getMessage());

		} catch (NotBoundException e) {

			System.err.println("Erro de Not Bound." + e.getMessage());

		} catch (Exception e) {

			System.err.println("Error - Client: " + e.getMessage());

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

	private static String generateShortId() {
		final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
		Random rnd = new SecureRandom();
		StringBuilder sb = new StringBuilder(4);
		for (int i = 0; i < 4; i++) {
			sb.append(ALPHABET.charAt(rnd.nextInt(ALPHABET.length())));
		}
		return sb.toString();
	}

}