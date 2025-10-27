# 🎯 Resumo Rápido - Apresentação RMI

## O que é o Projeto?
Sistema de votação eletrônica distribuída usando RMI (Remote Method Invocation) em Java.

---

## Arquitetura (30 segundos)
```
CLIENTE → RMI → SERVIDOR → MYSQL
```
- Cliente chama métodos do servidor como se fossem locais
- Servidor centraliza lógica e dados
- Banco MySQL persiste votos

---

## Componentes Principais

| Componente | Função |
|------------|--------|
| **Votacao.java** | Interface RMI (contrato) |
| **VotacaoServant.java** | Implementação no servidor |
| **VotacaoServidor.java** | Inicia Registry e Servant |
| **VotacaoCliente.java** | Interface para eleitores votarem |
| **DAO classes** | Acesso ao banco de dados |

---

## Como Funciona RMI?

1. **Servidor** cria Registry (porta 8080)
2. **Servidor** registra objeto com nome ("localhost/Votacao")
3. **Cliente** conecta ao Registry
4. **Cliente** faz lookup() para obter stub
5. **Cliente** chama métodos do stub
6. Stub **serializa** parâmetros e envia pela rede
7. Servidor processa e **retorna** resultado

---

## Principais Métodos RMI

```java
getCandidatos()              // Lista candidatos
isEleitor(eleitor)          // Verifica se pode votar
setVoto(eleitor, candidato) // Registra voto
getResultadoVotacao()       // Apuração
```

---

## Conceitos-Chave

### 1. Stub e Skeleton
- **Stub**: Representação local do objeto remoto (cliente)
- **Skeleton**: Recebe chamadas remotas (servidor)

### 2. Serialização
- Objetos → bytes → rede → objetos
- Requisito: Implementar `Serializable`

### 3. Registry
- Serviço de nomes (mapeia string → objeto remoto)
- Porta 8080 neste projeto

### 4. RemoteException
- Todas chamadas remotas podem lançar
- Tratamento obrigatório no cliente

---

## Fluxo de Votação (passo a passo)

1. **Cliente conecta** → Registry.lookup("localhost/Votacao")
2. **Verifica eleitor** → isEleitor(IP) retorna true/false
3. **Lista candidatos** → getCandidatos() retorna lista
4. **Usuário vota** → Digite número do candidato
5. **Registra voto** → setVoto(eleitor, candidato)
6. **Exibe resultado** → getResultadoVotacao()
7. **Fim** → Limite de 1 voto por IP atingido

---

## Controle de Votos

```java
// No VotacaoServant.java linha 18
private int quantidadeMaximaVoto = 1;

// Método isEleitor()
int votos = votoDAO.contarVotosPorEleitor(eleitorId);
if (votos < quantidadeMaximaVoto) {
    return true; // PODE VOTAR
}
return false; // NÃO PODE (já votou)
```

---

## Perguntas Prováveis e Respostas Curtas

### "Por que RMI e não REST?"
→ RMI é type-safe, nativo Java, mais eficiente para Java-Java.

### "Como garantir 1 voto por IP?"
→ Servidor consulta banco antes de permitir voto (isEleitor).

### "E se servidor cair?"
→ Cliente recebe RemoteException, voto não é registrado (atomicidade do banco).

### "Múltiplos clientes simultâneos?"
→ SIM! RMI suporta concorrência automática via thread pool.

### "O que é Serializable?"
→ Interface para converter objetos em bytes e enviar pela rede.

### "Diferença bind() vs rebind()?"
→ bind() falha se nome existe, rebind() substitui.

### "O que é o Registry?"
→ Serviço de nomes que mapeia strings para objetos remotos (catálogo telefônico).

### "Quantas chamadas remotas por voto?"
→ 4 chamadas: isEleitor, getCandidatos, setVoto, getResultado.

---

## Diagrama de Sequência Rápido

```
CLIENTE                    SERVIDOR                    DATABASE
  │                          │                           │
  │─ lookup ────────────────>│                           │
  │<── stub ─────────────────│                           │
  │                          │                           │
  │─ isEleitor ─────────────>│                           │
  │                          │── SELECT COUNT ─────────>│
  │                          │<── resultado ────────────│
  │<──── true ───────────────│                           │
  │                          │                           │
  │─ getCandidatos ─────────>│                           │
  │                          │── SELECT * ──────────────>│
  │                          │<── lista ─────────────────│
  │<── List ─────────────────│                           │
  │                          │                           │
  │─ setVoto ───────────────>│                           │
  │                          │── INSERT ────────────────>│
  │<── true ─────────────────│                           │
  │                          │                           │
  │─ getResultado ──────────>│                           │
  │                          │── COUNT + JOIN ──────────>│
  │                          │<── resultados ────────────│
  │<── String ───────────────│                           │
```

---

## Vantagens do RMI

✅ Type-safe (compilador verifica)  
✅ Transparência (parece local)  
✅ Eficiência (binário nativo)  
✅ Nativo Java (sem libs externas)  
✅ Suporta objetos complexos  

---

## Desvantagens do RMI

❌ Locked-in ao Java  
❌ Firewall issues  
❌ Complexidade no tratamento de exceções  
❌ Gerenciamento de versões  

---

## Padrões de Projeto Usados

1. **Singleton** - DatabaseConnection
2. **DAO** - Data Access Object (CandidatoDAO, VotoDAO...)
3. **Remote Proxy** - Stub RMI
4. **Value Object** - Candidato, Eleitor, Voto

---

## Estrutura do Banco

```sql
candidatos (id, nome, numero)
eleitores (id, identificador) -- identificador = IP
votos (id, eleitor_id, candidato_id)
```

---

## Como Executar (Demonstração)

### Terminal 1 - Servidor:
```bash
java -cp "bin;lib/mysql-connector-j-9.5.0.jar" br.com.grupo05.server.VotacaoServidor
```

### Terminal 2 - Cliente:
```bash
java -cp "bin;lib/mysql-connector-j-9.5.0.jar" br.com.grupo05.client.VotacaoCliente
```

---

## Resumo Final (1 minuto)

> "Implementamos um sistema de votação distribuído usando RMI em Java. O servidor centraliza a lógica de negócio e o acesso ao MySQL. Clientes se conectam via Registry na porta 8080 e chamam métodos remotamente como getCandidatos() e setVoto(). A serialização permite enviar objetos Java pela rede, e o controle de votos garante um voto por IP através de consultas ao banco. RMI oferece transparência de chamadas locais mantendo os benefícios de centralização."

---

## 🎤 Dicas de Apresentação

1. **Comece pelo diagrama** de arquitetura
2. **Demonstre execução** (servidor → cliente → votar)
3. **Explique o Stub** (maior conceito confuso)
4. **Mencione serialização** quando mostrar modelos
5. **Enfatize segurança** (consulta antes de votar)
6. **Termine com perguntas** (encorajar participação)

---

**Boa sorte! 💪**

