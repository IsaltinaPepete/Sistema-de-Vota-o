# Sistema de votação utilizando RMI(Remote Method Invocation) em Java

Sistema de votação utilizando RMI(Remote Method Invocation) com a linguagem Java para criar uma aplicação que realiza votação, o cliente ao se conectar ao servidor receberá uma lista dos candidatos e realizará o voto, sendo permitido que cada ip realize 5 votos.

## 🚀 Características

- **RMI (Remote Method Invocation)**: Comunicação entre cliente e servidor
- **Persistência em MySQL**: Todos os dados são salvos em banco de dados
- **Multi-cliente**: Vários clientes podem votar simultaneamente
- **Limite de votos**: Cada IP pode votar até 5 vezes
- **Apuração em tempo real**: Visualização dos resultados após cada voto

## 📋 Pré-requisitos

1. **Java JDK 8+**
2. **MySQL Server 5.7+**
3. **MySQL Connector/J** (driver JDBC)

## 🛠️ Instalação

### Passo 1: Configurar Banco de Dados
Veja instruções detalhadas em [SETUP_DATABASE.md](SETUP_DATABASE.md)

```bash
mysql -u root -p < database_schema.sql
```

### Passo 2: Baixar MySQL Connector
1. Baixe de: https://dev.mysql.com/downloads/connector/j/
2. Coloque o arquivo `.jar` na pasta `lib/`

### Passo 3: Configurar Credenciais
Edite `src/br/com/franciscochaves/database/DatabaseConnection.java`:
```java
private static final String USER = "root";      // Seu usuário
private static final String PASSWORD = "";      // Sua senha
```

### Passo 4: Compilar

**Windows:**
```bash
javac -cp "lib/mysql-connector-java-8.0.33.jar;src" -d bin src/br/com/franciscochaves/**/*.java
```

**Linux/Mac:**
```bash
javac -cp "lib/mysql-connector-java-8.0.33.jar:src" -d bin src/br/com/franciscochaves/**/*.java
```

## ▶️ Execução

### Terminal 1 - Servidor:

**Windows:**
```bash
java -cp "bin;lib/mysql-connector-java-8.0.33.jar" br.com.franciscochaves.server.VotacaoServidor
```

**Linux/Mac:**
```bash
java -cp "bin:lib/mysql-connector-java-8.0.33.jar" br.com.franciscochaves.server.VotacaoServidor
```

### Terminal 2 - Cliente:

**Windows:**
```bash
java -cp "bin;lib/mysql-connector-java-8.0.33.jar" br.com.franciscochaves.client.VotacaoCliente
```

**Linux/Mac:**
```bash
java -cp "bin:lib/mysql-connector-java-8.0.33.jar" br.com.franciscochaves.client.VotacaoCliente
```

## 📁 Estrutura do Projeto

```
sistema-votacao-rmi-java/
├── src/
│   └── br/com/franciscochaves/
│       ├── client/
│       │   └── VotacaoCliente.java
│       ├── server/
│       │   └── VotacaoServidor.java
│       ├── model/
│       │   ├── Candidato.java
│       │   ├── Eleitor.java
│       │   └── Voto.java
│       ├── util/
│       │   ├── Votacao.java (interface RMI)
│       │   └── VotacaoServant.java (implementação)
│       └── database/
│           ├── DatabaseConnection.java
│           ├── CandidatoDAO.java
│           ├── EleitorDAO.java
│           └── VotoDAO.java
├── lib/
│   └── mysql-connector-java-8.0.33.jar
├── database_schema.sql
├── SETUP_DATABASE.md
└── README.md
```

## 🎯 Como Funciona

1. **Servidor** inicia e se conecta ao MySQL
2. **Cliente** se conecta ao servidor via RMI (porta 8080)
3. Cliente recebe lista de candidatos do banco de dados
4. Cliente vota e o voto é salvo no banco
5. Apuração é exibida em tempo real
6. Limite de 5 votos por IP é controlado pelo banco

## 🔍 Consultas Úteis

Ver resultados da votação:
```sql
SELECT c.nome, c.numero, COUNT(v.id) as votos
FROM candidatos c
LEFT JOIN votos v ON c.id = v.candidato_id
GROUP BY c.id
ORDER BY votos DESC;
```

