# Sistema de Votação com RMI
## Apresentação para Docente e Colegas

---

## 📌 Visão Geral do Projeto

**Sistema de votação eletrônica distribuída** utilizando **RMI (Remote Method Invocation)** em Java.

**Objetivo**: Permitir que múltiplos clientes votem em candidatos através de uma aplicação servidor centralizada, com controle de um voto por IP.

---

## 🏗️ Arquitetura do Sistema

### Modelo Cliente-Servidor

```
┌─────────────┐                    ┌──────────────┐
│   CLIENTE   │ ◄──── RMI ──────► │   SERVIDOR   │
│             │                    │              │
│ Interface   │                    │  Lógica de   │
│ de Votação  │                    │  Negócio     │
└─────────────┘                    └──────┬───────┘
                                          │
                                          │ JDBC
                                          ▼
                                   ┌──────────────┐
                                   │    MySQL     │
                                   │   Database   │
                                   └──────────────┘
```

---

## 🔍 O que é RMI?

**RMI (Remote Method Invocation)** = Invocação Remota de Métodos

- Permite que objetos em **máquinas diferentes** se comuniquem
- Cliente pode **chamar métodos ump servidor** como se fossem locais
- **Arquitetura distribuída** - código compartilhado entre máquinas
- Usa **sockets e serialização** para transmitir objetos

### Por que usar RMI?

✅ **Transparência**: Cliente usa objetos remotos como locais  
✅ **Distribuição**: Múltiplos clientes conectados simultaneamente  
✅ **Segurança**: Todos os votos centralizados no servidor  

---

## 📦 Estrutura dos Componentes

### 1️⃣ **Interface RMI** (`Votacao.java`)

```1:18:src/br/com/grupo05/util/Votacao.java
package br.com.grupo05.util;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

import br.com.grupo05.model.Candidato;
import br.com.grupo05.model.Eleitor;;

public interface Votacao extends Remote{

	public List<Candidato> getCandidatos() throws RemoteException ;
	public boolean setVoto(Eleitor eleitor, Candidato candidato) throws RemoteException;
	public String getResultadoVotacao() throws RemoteException;
	public boolean isEleitor(Eleitor eleitor) throws RemoteException;
	
}
```

**Explicação**:
- Estende `Remote` = marca como interface remota
- Todos os métodos lançam `RemoteException`
- Define **contrato** entre cliente e servidor
- Métodos públicos que podem ser chamados remotamente

---

### 2️⃣ **Implementação do Servidor** (`VotacaoServant.java`)

```15:29:src/br/com/grupo05/util/VotacaoServant.java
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
```

**Explicação**:
- `extends UnicastRemoteObject` = ativa comunicação remota via TCP
- Implementa interface `Votacao` = fornece implementação real
- Usa **DAO (Data Access Object)** para acessar banco de dados
- `quantidadeMaximaVoto = 1` = **limita a 1 voto por eleitor**

---

#### **Método: `getCandidatos()`**

```31:39:src/br/com/grupo05/util/VotacaoServant.java
	@Override
	public List<Candidato> getCandidatos() throws RemoteException {

		try {
			return candidatoDAO.listarTodos();
		} catch (SQLException e) {
			throw new RemoteException("Erro ao buscar candidatos: " + e.getMessage());
		}
	}
```

**Função**: Retorna lista de todos os candidatos cadastrados

---

#### **Método: `setVoto()`** - Registra voto

```41:63:src/br/com/grupo05/util/VotacaoServant.java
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
```

**Passos**:
1. Verifica se eleitor pode votar (`isEleitor()`)
2. Busca/cria eleitor no banco
3. Busca ID do candidato pelo número
4. Registra voto no banco
5. Retorna `true` se sucesso, `false` se erro

---

#### **Método: `isEleitor()`** - Controla limite de votos

```75:92:src/br/com/grupo05/util/VotacaoServant.java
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
```

**Explicação**:
- Conta votos do eleitor no banco
- Retorna `true` se votos < 1 (pode votar)
- Retorna `false` se já votou (limite atingido)

---

#### **Método: `getResultadoVotacao()`**

```94:110:src/br/com/grupo05/util/VotacaoServant.java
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
```

**Função**: Monta string com resultados da votação

---

### 3️⃣ **Servidor RMI** (`VotacaoServidor.java`)

```10:31:src/br/com/grupo05/server/VotacaoServidor.java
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
```

**O que acontece**:
1. **Linha 18**: Testa conexão com MySQL
2. **Linha 19**: Cria registry RMI na porta **8080**
3. **Linha 20**: Instancia `VotacaoServant` (objeto remoto)
4. **Linha 21**: Registra objeto com nome `"localhost/Votacao"`
5. **Linha 22**: Servidor fica **aguardando conexões**

**Registry**: É o "diretório telefônico" do RMI - guarda nomes de objetos remotos

---

### 4️⃣ **Cliente RMI** (`VotacaoCliente.java`)

#### Conectando ao servidor

```28:36:src/br/com/grupo05/client/VotacaoCliente.java
		try {

			registry = LocateRegistry.getRegistry(8080);

			votacao = (Votacao) registry.lookup("localhost/Votacao");

			ipDaMaquina = InetAddress.getLocalHost().getHostAddress();
			eleitor = new Eleitor(ipDaMaquina);
```

**Passos**:
1. **Linha 30**: Conecta ao registry na porta 8080
2. **Linha 32**: Busca objeto remoto pelo nome
3. **Linha 35**: Pega IP da máquina do cliente
4. **Linha 36**: Cria eleitor com o IP

**Importante**: O objeto `votacao` aqui é uma **referência remota** (stub), não o objeto real!

---

#### Verificando se pode votar

```37:41:src/br/com/grupo05/client/VotacaoCliente.java
			if (votacao.isEleitor(eleitor)) {

				candidatos = votacao.getCandidatos();

				listarCandidatos(candidatos);
```

**RMI em ação**: `votacao.isEleitor(eleitor)` é uma **chamada remota**!  
- Objeto `eleitor` é **serializado** e enviado pela rede
- Servidor recebe, processa e retorna resposta

---

#### Recebendo votos

```43:92:src/br/com/grupo05/client/VotacaoCliente.java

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
```

**Fluxo de votação**:
1. Solicita número do candidato
2. Valida se é número válido
3. Busca candidato na lista (nova chamada remota!)
4. Registra voto via RMI (`setVoto()`)
5. Exibe resultados em tempo real (`getResultadoVotacao()`)

---

### 5️⃣ **Modelos de Dados**

Todos implementam `Serializable` para **transitarem pela rede**:

#### `Candidato.java`

```5:11:src/br/com/grupo05/model/Candidato.java
public class Candidato implements Serializable {

	private static final long serialVersionUID = 1L;
	
	private String nome;
	private int numero;
```

#### `Eleitor.java`

```5:13:src/br/com/grupo05/model/Eleitor.java
public class Eleitor implements Serializable{
	
	private static final long serialVersionUID = 1L;
	 
	private String id;
	
	public Eleitor(String indentificador) {
		this.id = indentificador;
	}
```

**Por que `Serializable`?** Objetos precisam ser convertidos em bytes para trafegar pela rede via RMI.

---

### 6️⃣ **Acesso ao Banco de Dados**

#### Conexão (`DatabaseConnection.java`)

```15:30:src/br/com/grupo05/database/DatabaseConnection.java
	public static Connection getConnection() throws SQLException {
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
			
			if (connection == null || connection.isClosed()) {
				connection = DriverManager.getConnection(URL, USER, PASSWORD);
			}
			
			return connection;
			
		} catch (ClassNotFoundException e) {
			throw new SQLException("Driver MySQL não encontrado: " + e.getMessage());
		} catch (SQLException e) {
			throw e;
		}
	}
```

**Padrão Singleton**: Uma única conexão reutilizada

#### DAO - Data Access Object

Padrão que separa lógica de negócio do acesso a dados:

**`CandidatoDAO`**: Operações com candidatos  
**`EleitorDAO`**: Operações com eleitores  
**`VotoDAO`**: Operações com votos  

Exemplo - `VotoDAO.registrarVoto()`:

```12:25:src/br/com/grupo05/database/VotoDAO.java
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
```

---

## 🔄 Fluxo Completo de Execução

```
┌─────────────────────────────────────────────────────────────┐
│ 1. SERVIDOR INICIA                                          │
│    • Cria Registry na porta 8080                           │
│    • Instancia VotacaoServant                              │
│    • Registra objeto remoto                                │
│    • Aguarda conexões                                      │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ 2. CLIENTE CONECTA                                          │
│    • Localiza Registry (porta 8080)                        │
│    • Faz lookup("localhost/Votacao")                       │
│    • Recebe stub (referência remota)                       │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ 3. VERIFICA ELEITOR                                         │
│    CLIENTE → SERVIDOR: isEleitor(eleitor)                  │
│    • Serializa objeto Eleitor (IP)                         │
│    • Envia pela rede                                        │
│    • Servidor busca no banco                                │
│    • Servidor conta votos                                   │
│    • Servidor retorna boolean                               │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ 4. BUSCA CANDIDATOS                                         │
│    CLIENTE → SERVIDOR: getCandidatos()                     │
│    • Servidor consulta MySQL                                │
│    • Retorna List<Candidato>                               │
│    • Cliente exibe lista                                    │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ 5. REGISTRA VOTO                                            │
│    CLIENTE → SERVIDOR: setVoto(eleitor, candidato)         │
│    • Serializa ambos objetos                                │
│    • Servidor valida                                        │
│    • Servidor insere no MySQL                               │
│    • Retorna boolean                                        │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ 6. EXIBE RESULTADOS                                         │
│    CLIENTE → SERVIDOR: getResultadoVotacao()               │
│    • Servidor conta votos por candidato                    │
│    • Retorna String formatada                               │
│    • Cliente exibe apuração                                 │
└─────────────────────────────────────────────────────────────┘
```

---

## 🎓 Conceitos Importantes

### 1. **Stub e Skeleton**

**Stub** (Cliente): Representação local do objeto remoto  
**Skeleton** (Servidor): Recebe chamadas e delega ao objeto real  

RMI cria automaticamente via `UnicastRemoteObject`

### 2. **Serialização**

Objetos Java → bytes → rede → objetos Java

**Requisitos**:
- Implementar `Serializable`
- Ter `serialVersionUID`
- Todos atributos seriam serializáveis

### 3. **Exception Handling**

`RemoteException` é especial porque:
- Pode ocorrer por **problemas de rede**
- Implementado automaticamente pelo RMI
- Deve ser tratada ou propagada

---

## 🎤 Perguntas Frequentes

### Q1: Por que usar RMI ao invés de REST/SOAP?

**R**: RMI é **type-safe** e permite trabalhar com objetos Java nativos diretamente, enquanto REST trabalha com HTTP/JSON. RMI é mais eficiente para aplicações Java puras.

### Q2: Como o RMI garante que o voto não será duplicado?

**R**: Não é o RMI que garante, mas sim a **lógica de negócio** no `VotacaoServant`:
```java
if (quantidadeDeVotos < quantidadeMaximaVoto) {
    return true; // pode votar
}
```
O servidor verifica no banco antes de permitir voto.

### Q3: O que acontece se o servidor cair durante a votação?

**R**: O cliente recebe `RemoteException` e deve tratar o erro. O voto não é registrado se não completar o método `setVoto()`.

### Q4: Múltiplos clientes podem votar simultaneamente?

**R**: **SIM!** RMI suporta concorrência. Cada cliente tem seu próprio stub e o servidor processa requisições em paralelo. O banco de dados garante a integridade dos dados.

### Q5: Por que usar `rebind()` ao invés de `bind()`?

**R**: `rebind()` **substitui** o objeto se já existir. `bind()` lança exceção se o nome já estiver registrado. `rebind()` é mais seguro para reinicialização do servidor.

### Q6: Como funciona a identificação de eleitores?

**R**: Usa **endereço IP** da máquina do cliente (`InetAddress.getLocalHost().getHostAddress()`). Múltiplas pessoas na mesma rede/computador são identificadas como o mesmo eleitor.

**Limitação**: Não ideal para ambientes com proxy/NAT.

### Q7: O que é o `Registry`?

**R**: É um **serviço de nomes** que mapeia strings (nomes) para objetos remotos. Funciona como uma "tabela telefônica" para encontrar objetos distribuídos.

### Q8: Por que o limite de votos é 1 se o README diz 5?

**R**: No código atual, `quantidadeMaximaVoto = 1` (linha 18 de `VotacaoServant.java`). O README está desatualizado.

---

## 📊 Diagrama de Sequência

```
CLIENTE                    REGISTRY                  SERVIDOR                    DATABASE
  │                          │                          │                           │
  │── lookup("Votacao") ────>│                          │                           │
  │<──── stub ───────────────│                          │                           │
  │                          │                          │                           │
  │── isEleitor(eleitor) ──────────────────────────────>│                           │
  │                          │                          │── SELECT COUNT() ────────>│
  │                          │                          │<──── resultado ───────────│
  │<──────────── true ──────────────────────────────────│                           │
  │                          │                          │                           │
  │── getCandidatos() ─────────────────────────────────>│                           │
  │                          │                          │── SELECT * ──────────────>│
  │                          │                          │<──── lista ───────────────│
  │<──── List<Candidato> ───────────────────────────────│                           │
  │                          │                          │                           │
  │── setVoto(e,c) ────────────────────────────────────>│                           │
  │                          │                          │── INSERT ────────────────>│
  │                          │                          │<──── OK ──────────────────│
  │<──── true ──────────────────────────────────────────│                           │
  │                          │                          │                           │
  │── getResultado() ──────────────────────────────────>│                           │
  │                          │                          │── SELECT + COUNT ────────>│
  │                          │                          │<──── resultados ──────────│
  │<──── String ────────────────────────────────────────│                           │
```

---

## 🛠️ Tecnologias Utilizadas

- **Java RMI**: Comunicação distribuída
- **MySQL**: Banco de dados relacional
- **JDBC**: Conexão com banco
- **Padrão DAO**: Separação de responsabilidades
- **Serialização Java**: Transferência de objetos

---

## ✅ Vantagens do RMI

1. ✅ **Transparência**: Código cliente parece local
2. ✅ **Type Safety**: Compilador verifica tipos
3. ✅ **Performance**: Protocolo binário eficiente
4. ✅ **Segurança**: Acesso controlado pelo servidor

## ⚠️ Desvantagens do RMI

1. ⚠️ **Vendido ao Java**: Apenas aplicações Java
2. ⚠️ **Firewalls**: Portas dinâmicas podem ser bloqueadas
3. ⚠️ **Complexidade**: Gerenciamento de exceções remotas
4. ⚠️ **Versionamento**: Mudanças na interface quebram clientes antigos

---

## 📝 Resumo Executivo

**O que construímos?**  
Sistema de votação distribuída com RMI

**Como funciona?**  
Cliente chama métodos do servidor como se fossem locais

**Diferencial?**  
Centralização de dados, controle de votos, resultados em tempo real

**Tecnologias?**  
Java + RMI + MySQL + JDBC

---

## 🚀 Demonstração Prática

### Executar Servidor:
```bash
java -cp "bin;lib/mysql-connector-j-9.5.0.jar" br.com.grupo05.server.VotacaoServidor
```

### Executar Cliente (novo terminal):
```bash
java -cp "bin;lib/mysql-connector-j-9.5.0.jar" br.com.grupo05.client.VotacaoCliente
```

**Observação**: Como o código usa `localhost` fixo, cliente e servidor devem estar na mesma máquina ou o servidor deve escutar na interface correta de rede.

---

## 🙏 Obrigado pela Atenção!

**Perguntas?**

