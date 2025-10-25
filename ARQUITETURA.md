# 🏗️ Arquitetura do Sistema de Votação RMI + MySQL

## 📊 Diagrama de Fluxo Completo

```
┌──────────────────────────────────────────────────────────────────────┐
│                         MÁQUINA DO CLIENTE                            │
│                                                                       │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │ VotacaoCliente.java                                          │    │
│  │                                                              │    │
│  │  1. Conecta ao RMI Registry (porta 8080)                    │    │
│  │  2. Lookup: "localhost/Votacao"                             │    │
│  │  3. Recebe STUB (proxy) do objeto remoto                    │    │
│  │                                                              │    │
│  │  votacao.getCandidatos() ─────────┐                         │    │
│  │  votacao.setVoto(eleitor, cand) ──┼─────────RMI─────────┐   │    │
│  │  votacao.getApuracaoEleicao() ────┘                     │   │    │
│  └─────────────────────────────────────────────────────────│───┘    │
└──────────────────────────────────────────────────────────────│────────┘
                                                              │
                              REDE (porta 8080)              │
                                                              │
┌──────────────────────────────────────────────────────────────│────────┐
│                         MÁQUINA DO SERVIDOR                  │         │
│                                                              ▼         │
│  ┌─────────────────────────────────────────────────────────────┐     │
│  │ VotacaoServidor.java                                        │     │
│  │                                                              │     │
│  │  1. Cria RMI Registry (porta 8080)                          │     │
│  │  2. Instancia VotacaoServant                                │     │
│  │  3. Registra como "localhost/Votacao"                       │     │
│  └──────────────────────────┬───────────────────────────────────┘     │
│                             │                                         │
│  ┌──────────────────────────▼───────────────────────────────────┐    │
│  │ VotacaoServant.java (Implementação da interface Votacao)     │    │
│  │                                                               │    │
│  │  - getCandidatos()         → CandidatoDAO.listarTodos()     │    │
│  │  - setVoto()               → VotoDAO.registrarVoto()         │    │
│  │  - getApuracaoEleicao()    → VotoDAO.contarVotos()          │    │
│  │  - isEleitor()             → VotoDAO.contarVotosPorEleitor()│    │
│  └──────────────────────────┬───────────────────────────────────┘    │
│                             │                                         │
│  ┌──────────────────────────▼───────────────────────────────────┐    │
│  │ Camada DAO (Data Access Object)                              │    │
│  │                                                               │    │
│  │  ┌────────────────┐  ┌────────────┐  ┌──────────────┐       │    │
│  │  │ CandidatoDAO   │  │ EleitorDAO │  │  VotoDAO     │       │    │
│  │  │                │  │            │  │              │       │    │
│  │  │ - listarTodos()│  │ - buscar() │  │ - registrar()│       │    │
│  │  │ - buscarPorId()│  │ - inserir()│  │ - contar()   │       │    │
│  │  └────────┬───────┘  └─────┬──────┘  └──────┬───────┘       │    │
│  └───────────│──────────────────│────────────────│───────────────┘    │
│              │                  │                │                    │
│  ┌───────────▼──────────────────▼────────────────▼───────────────┐   │
│  │ DatabaseConnection.java                                        │   │
│  │                                                                │   │
│  │  URL: jdbc:mysql://localhost:3306/sistema_votacao            │   │
│  │  USER: root                                                    │   │
│  │  PASSWORD: ****                                               │   │
│  │                                                                │   │
│  │  - getConnection()  → Retorna Connection ativa                │   │
│  │  - closeConnection() → Fecha conexão                          │   │
│  └────────────────────────────────┬───────────────────────────────┘   │
└──────────────────────────────────│────────────────────────────────────┘
                                   │
                            JDBC Driver
                   (mysql-connector-j-8.0.33.jar)
                                   │
┌──────────────────────────────────▼────────────────────────────────────┐
│                          MySQL SERVER (porta 3306)                     │
│                                                                        │
│  ┌──────────────────────────────────────────────────────────────┐    │
│  │ Database: sistema_votacao                                     │    │
│  │                                                               │    │
│  │  ┌─────────────────┐                                         │    │
│  │  │   candidatos    │                                         │    │
│  │  ├─────────────────┤                                         │    │
│  │  │ id (PK)         │                                         │    │
│  │  │ nome            │                                         │    │
│  │  │ numero (UNIQUE) │                                         │    │
│  │  └─────────────────┘                                         │    │
│  │                                                               │    │
│  │  ┌─────────────────┐                                         │    │
│  │  │   eleitores     │                                         │    │
│  │  ├─────────────────┤                                         │    │
│  │  │ id (PK)         │                                         │    │
│  │  │ identificador   │  ← IP da máquina do eleitor            │    │
│  │  └─────────────────┘                                         │    │
│  │                                                               │    │
│  │  ┌─────────────────┐                                         │    │
│  │  │     votos       │                                         │    │
│  │  ├─────────────────┤                                         │    │
│  │  │ id (PK)         │                                         │    │
│  │  │ eleitor_id (FK) │  ───┐                                  │    │
│  │  │ candidato_id(FK)│  ───┼─→ Foreign Keys                   │    │
│  │  │ data_voto       │     │                                  │    │
│  │  └─────────────────┘     │                                  │    │
│  └──────────────────────────│───────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────────┘
```

---

## 🔄 Fluxo de Execução: Votar em um Candidato

### Passo 1: Cliente chama método remoto
```java
// VotacaoCliente.java
votacao.setVoto(eleitor, candidato);
```

### Passo 2: RMI serializa e envia pela rede
```
Cliente → [Serializa objeto] → [Envia bytes pela porta 8080] → Servidor
```

### Passo 3: Servidor recebe e desserializa
```java
// VotacaoServant.java (no servidor)
public boolean setVoto(Eleitor eleitor, Candidato candidato) {
    // Agora o servidor TEM os objetos
```

### Passo 4: Servidor consulta/insere no banco
```java
// VotacaoServant.java
int eleitorId = eleitorDAO.buscarOuCriarEleitor(eleitor);
```

```java
// EleitorDAO.java
SELECT id FROM eleitores WHERE identificador = '192.168.1.100'
// Se não existir:
INSERT INTO eleitores (identificador) VALUES ('192.168.1.100')
```

### Passo 5: Registrar voto no banco
```java
// VotoDAO.java
INSERT INTO votos (eleitor_id, candidato_id) VALUES (1, 5)
```

### Passo 6: Retornar resultado ao cliente
```
Servidor → [Serializa: true] → [Envia bytes] → Cliente
```

### Passo 7: Cliente recebe resposta
```java
// VotacaoCliente.java
if (votacao.setVoto(eleitor, candidato)) {
    System.out.println("Voto realizado!"); // ✓ Sucesso!
}
```

---

## 🎯 Principais Mudanças Implementadas

### ✅ ANTES (Código Original)
```java
// VotacaoServant.java - ANTES
private List<Candidato> candidatos;  // ← Dados em MEMÓRIA
private List<Voto> votos = new ArrayList<>();

public boolean setVoto(...) {
    votos.add(voto);  // ← Perde dados ao reiniciar
}
```

**Problema:** Se o servidor reiniciar, **todos os votos são perdidos**!

---

### ✅ DEPOIS (Com MySQL)
```java
// VotacaoServant.java - DEPOIS
private CandidatoDAO candidatoDAO;  // ← Acessa banco de dados
private VotoDAO votoDAO;
private EleitorDAO eleitorDAO;

public boolean setVoto(...) {
    int eleitorId = eleitorDAO.buscarOuCriarEleitor(eleitor);
    int candidatoId = candidatoDAO.buscarIdPorNumero(...);
    return votoDAO.registrarVoto(eleitorId, candidatoId);  
    // ↑ Salva no MySQL! Dados PERSISTENTES
}
```

**Benefício:** Dados **persistem** mesmo se o servidor reiniciar!

---

## 🔐 Segurança e Controle

### Limite de 5 votos por IP:

```java
// VotacaoServant.java
public boolean isEleitor(Eleitor eleitor) {
    int eleitorId = eleitorDAO.buscarOuCriarEleitor(eleitor);
    int quantidadeDeVotos = votoDAO.contarVotosPorEleitor(eleitorId);
    
    return quantidadeDeVotos < 5;  // Máximo 5 votos
}
```

```sql
-- VotoDAO.java executa:
SELECT COUNT(*) FROM votos WHERE eleitor_id = 1
```

---

## 📦 Arquivos Criados

### 🆕 Novos Pacotes:
- `database/` → Classes de acesso ao banco de dados

### 🆕 Novos Arquivos Java:
1. `DatabaseConnection.java` → Gerencia conexão MySQL
2. `CandidatoDAO.java` → CRUD de candidatos
3. `EleitorDAO.java` → CRUD de eleitores
4. `VotoDAO.java` → CRUD de votos

### 🆕 Scripts e Configuração:
1. `database_schema.sql` → Cria banco e tabelas
2. `download_mysql_connector.ps1` → Baixa driver JDBC
3. `compile.bat` → Compila projeto
4. `run_server.bat` → Inicia servidor
5. `run_client.bat` → Inicia cliente

### 📝 Documentação:
1. `SETUP_DATABASE.md` → Guia completo de setup
2. `QUICK_START.md` → Início rápido
3. `ARQUITETURA.md` → Este arquivo
4. `README.md` → Atualizado com novas instruções

---

## 🚀 Vantagens da Arquitetura

| Característica | Descrição |
|----------------|-----------|
| **Persistência** | Dados salvos no MySQL, não se perdem |
| **Escalabilidade** | Múltiplos clientes podem conectar simultaneamente |
| **Separação de Camadas** | Cliente ↔ RMI ↔ Servidor ↔ DAO ↔ MySQL |
| **Controle de Votos** | Banco garante limite de 5 votos por IP |
| **Auditoria** | Todas as votações ficam registradas com timestamp |
| **Integridade** | Foreign Keys garantem consistência dos dados |
| **Concorrência** | MySQL gerencia acessos simultâneos |

