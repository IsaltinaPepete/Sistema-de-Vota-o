# Perguntas e Respostas - Sistema de Votação RMI

## 🎯 Perguntas Técnicas sobre RMI

### 1. **O que é RMI e por que você escolheu essa tecnologia?**

**R**: RMI (Remote Method Invocation) é uma API Java que permite **invocação remota de métodos** entre objetos em máquinas diferentes. Escolhi porque:
- É nativo do Java (não precisa de bibliotecas externas)
- Permite trabalhar com objetos Java diretamente (type-safe)
- Mais eficiente que HTTP/REST para comunicação Java-Java
- Suporta concorrência automaticamente

**Exemplo prático**: Quando o cliente chama `votacao.setVoto(eleitor, candidato)`, o método executa no servidor, não localmente.

---

### 2. **Como o RMI funciona internamente?**

**R**: O RMI usa 5 componentes principais:

1. **Interface Remota** (`Votacao.java`) - Define contrato de métodos
2. **Implementação** (`VotacaoServant.java`) - Objeto real no servidor
3. **Registry** - Serviço de nomes (porta 8080) que mapeia nomes para objetos
4. **Stub** (Cliente) - Proxy local que representa o objeto remoto
5. **Skeleton** (Servidor) - Recebe chamadas e delega ao objeto

**Fluxo**: Cliente → Stub → Rede → Skeleton → Objeto Real

---

### 3. **Por que os objetos precisam ser Serializable?**

**R**: Quando enviamos um objeto pela rede (como `Eleitor` ou `Candidato`), ele precisa ser **convertido em bytes** para trafegar. A serialização faz isso:
- Converte objeto Java → array de bytes
- Envia pela rede via sockets TCP
- Reconstrói array de bytes → objeto Java no destino

**Sem Serializable**: `NotSerializableException` é lançada.

---

### 4. **O que acontece se dois clientes votarem simultaneamente?**

**R**: **Funciona normalmente!** O RMI suporta múltiplos clientes simultaneamente porque:
- Cada cliente possui seu próprio stub (thread separada)
- O servidor usa thread pool para processar requisições em paralelo
- O banco de dados (MySQL) controla concorrência com **transações**

**Race condition**: O método `setVoto()` consulta e insere atômicamente, garantindo um voto por eleitor.

---

### 5. **Como garantir que cada IP vote apenas uma vez?**

**R**: A lógica está no método `isEleitor()`:

```java
int quantidadeDeVotos = votoDAO.contarVotosPorEleitor(eleitorId);
if (quantidadeDeVotos < quantidadeMaximaVoto) {
    return true; // pode votar
}
```

**Antes de cada voto**, o servidor consulta o banco para verificar quantos votos o eleitor já fez. Se < 1, permite votar.

---

### 6. **O que acontece se o servidor cair durante a votação?**

**R**: O cliente recebe uma `RemoteException`:

```java
catch (RemoteException e) {
    System.err.println(e.getMessage());
}
```

**O voto NÃO é registrado** porque o banco de dados garante atomicidade:
- Ou o INSERT completa (commit)
- Ou não insere nada (rollback)

Se o servidor cair no meio, o banco reverte automaticamente.

---

### 7. **Por que usar UnicastRemoteObject?**

**R**: `UnicastRemoteObject` ativa a funcionalidade remota do objeto:

```java
public class VotacaoServant extends UnicastRemoteObject implements Votacao
```

**O que ele faz**:
- Cria stub e skeleton automaticamente
- Abre socket TCP para comunicações
- Implementa equinocidades de marshalling/unmarshalling (serialização)
- Gerencia threads de comunicação

**Sem ele**: O objeto não pode ser invocado remotamente.

---

### 8. **Qual a diferença entre bind() e rebind()?**

**R**:
- `bind()` - Registra objeto apego com nome. **Falha** se nome já existe
- `rebind()` - **Substitui** objeto se nome já existe

```java
registry.rebind("localhost/Votacao", votacao); // Sempre funciona
registry.bind("localhost/Votacao", votacao);   // Erro se nome existe
```

Usamos `rebind()` para permitir reiniciar o servidor sem erros.

---

### 9. **Como o stub funciona?**

**R**: O stub é um **proxy local** que representa o objeto remoto:

```java
Votacao votacao = (Votacao) registry.lookup("localhost/Votacao");
// 'votacao' aqui é um stub, não o objeto real
```

Quando chamamos `votacao.setVoto()`, o stub:
1. Serializa os parâmetros (`eleitor`, `candidato`)
2. Envia via socket TCP para o servidor
3. Aguarda resposta
4. Deserializa o resultado (`boolean`)

**Tudo transparente** - parece uma chamada local!

---

### 10. **O que é o Registry e para que serve?**

**R**: O Registry é um **serviço de nomes** distribuído:

```java
registry = LocateRegistry.createRegistry(8080); // Cria
registry.rebind("localhost/Votacao", objeto);   // Registra
registry.lookup("localhost/Votacao");           // Busca
```

**Analogia**: Como um "catálogo telefônico" que mapeia nomes (string) para objetos remotos.

**Vantagem**: Cliente só precisa conhecer o nome, não a localização exata do objeto.

---

## 🔒 Perguntas sobre Segurança e Integridade

### 11. **Como prevenir fraude eleitoral?**

**R**: O sistema atual usa **identificação por IP**, que tem limitações:
- ✅ Impede múltiplos votos do mesmo computador
- ❌ Não previne usar VPN diferente
- ❌ Não previne votar de redes diferentes

**Sugestões**:
- Autenticação com CPF/credencial
- Token temporário único
- RMI Security Manager (permissões)

---

### 12. **Os dados são trafegados criptografados?**

**R**: **NÃO**. RMI padrão não usa criptografia. Dados trafegam em **texto claro** pela rede.

**Para produção**:
- Usar **RMI com SSL/TLS** 
- Ativar `RMISocketFactory` com criptografia
- Implementar autenticação de clientes

---

### 13. **Como garantir que o servidor não foi adulterado?**

**R**: Com RMI padrão, **não há garantia**. Cliente confia no servidor.

**Soluções**:
- **Assinatura digital** de objetos
- **Codebase específica** remota
- **Validação de resultado** via hash/checksum

---

## 🗄️ Perguntas sobre Banco de Dados

### 14. **Qual a estrutura do banco de dados?**

**R**: Três tabelas principais:

```sql
candidatos (id, nome, numero)
eleitores (id, identificador) -- identificador = IP
votos (id, eleitor_id, candidato_id)
```

**Relacionamentos**:
- Um eleitor pode ter vários votos (mas controle limita a 1)
- Um candidato recebe vários votos
- Votos relacionam eleitor → candidato

---

### 15. **Por que usar DAO ao invés de SQL direto no código?**

**R**: **Padrão DAO (Data Access Object)** separa responsabilidades:

```java
// ❌ RUIM: SQL misturado com lógica de negócio
public boolean votar(Eleitor e, Candidato c) {
    String sql = "INSERT INTO...";
    // código SQL aqui
}

// ✅ BOM: DAO encapsula SQL
public boolean votar(Eleitor e, Candidato c) {
    eleitorDAO.buscarOuCriarEleitor(e);
    votoDAO.registrarVoto(e, c);
}
```

**Vantagens**:
- Código mais limpo
- Fácil mudar banco (só trocar DAO)
- Reutilização de código
- Testes mais fáceis

---

### 16. **Como funciona o PreparedStatement?**

**R**: `PreparedStatement` previne **SQL Injection** e melhora performance:

```java
String sql = "INSERT INTO votos (eleitor_id, candidato_id) VALUES (?, ?)";
PreparedStatement stmt = conn.prepareStatement(sql);
stmt.setInt(1, eleitorId);    // Substitui primeiro ?
stmt.setInt(2, candidatoId);  // Substitui segundo ?
stmt.executeUpdate();
```

**Vantagens**:
- **Segurança**: Parâmetros escapados automaticamente
- **Performance**: SQL compilado uma vez, reutilizado
- **Legibilidade**: Mais claro que concatenação de strings

---

## 🚀 Perguntas sobre Arquitetura

### 17. **Por que separar Model, DAO e Servant?**

**R**: **Separação de responsabilidades**:

- **Model** (`Candidato`, `Eleitor`, `Voto`): Representa dados (POJO)
- **DAO**: Acesso ao banco de dados (SQL)
- **Servant**: Lógica de negócio (regras de negócio)

**Vantagem**: Cada classe tem **uma responsabilidade**, facilitando manutenção.

---

### 18. **Quantos clientes podem se conectar simultaneamente?**

**R**: **Limitado apenas pelo servidor**:
- RMI usa pool de threads (default: ilimitado, mas configuravel)
- Limite prático: Recursos do servidor (RAM, CPU)
- Cada cliente usa ~1 thread durante chamada remota

**Teste**: Poderíamos ter 100 clientes votando simultaneamente se o hardware suportar.

---

### 19. **Como você faria para adicionar mais segurança?**

**R**: Implementaria:
1. **Autenticação**: CPF/credencial antes de votar
2. **Criptografia**: RMISocketFactory com SSL
3. **Auditoria**: Log de todos os votos com timestamp
4. **Validação**: Assinatura digital nos objetos
5. **Timeouts**: Expiracao de sessão de votação

```java
// Exemplo: Autenticação
public boolean autenticar(String cpf, String senha) throws RemoteException;
```

---

### 20. **Por que usar Registry na porta 8080 e não 1099 (padrão RMI)?**

**R**: Pode usar **qualquer porta**! Escolhi 8080 porque:
- É familiar (HTTP também usa)
- Evita conflitos (1099 pode estar em uso por outras aplicações)
- Funciona melhor com firewalls corporativos

**Importante**: Cliente deve usar a mesma porta configurada no servidor.

---

## 🐛 Perguntas sobre Bugs e Problemas

### 21. **O que acontece se o cliente entrar com número inválido?**

**R**: O método `verificarCandidato()` retorna `null`:

```java
candidato = verificarCandidato(voto, votacao.getCandidatos());

if (candidato != null) {
    // candidato válido
} else {
    System.out.println("Candidato não existe, tente novamente!");
}
```

Cliente é **informado do erro** e pode tentar novamente.

---

### 22. **E se o eleitor tentar votar duas vezes?**

**R**: Primeira chamada `isEleitor()` retorna `true` (0 votos). Segunda vez retorna `false` (1 voto ≥ limite):

```java
if (quantidadeDeVotos < quantidadeMaximaVoto) { // 1 < 1 = false
    return true;
}
return false; // Não pode votar
```

Cliente recebe mensagem: "Você já realizou sua votação, atingiu o limite!"

---

### 23. **Como depurar se algo der errado?**

**R**: 
1. Verificar logs do servidor (exceções impressas)
2. Verificar conexão com MySQL (linha 18 do servidor)
3. Verificar Registry (porta 8080 disponível)
4. Usar `System.out.println()` para rastreamento
5. Verificar objetos serializados (todos implementam Serializable)

```java
System.out.println("Debug: EleitorID = " + eleitorId);
```

---

## 📊 Perguntas sobre Performance

### 24. **O sistema é escalável?**

**R**: **Até certo ponto**:
- ✅ Servidor pode ter múltiplos clientes
- ✅ Banco de dados pode ser otimizado com índices
- ❌ Registry é single-threaded (pode ser gargalo)
- ❌ Sem load balancing

**Para escalar**:
- Múltiplos servidores com Registry replicado
- Pool de conexões no banco
- Cache de candidatos (reduz consultas SQL)

---

### 25. **Quantas chamadas remotas são feitas por voto?**

**R**: **4 chamadas remotas** por sessão de votação:

1. `isEleitor()` - Verifica se pode votar
2. `getCandidatos()` - Lista candidatos
3. `setVoto()` - Registra voto
4. `getResultadoVotacao()` - Exibe resultados

**Otimização**: Cache de candidatos no cliente reduz para 3 chamadas.

---

## 🎓 Perguntas Acadêmicas

### 26. **Quais padrões de projeto você usou?**

**R**:
1. **Singleton**: `DatabaseConnection` (uma única conexão)
2. **DAO**: CandidatoDAO, EleitorDAO, VotoDAO (acesso a dados)
3. **Remote Proxy**: Stub RMI (representa objeto remoto localmente)
4. **Value Object**: Candidato, Eleitor, Voto (objetos de dados)

---

### 27. **Como você faria para expandir o sistema?**

**R**: 
1. Adicionar candidatos dinamicamente (não apenas no banco)
2. Criar interface gráfica (Swing/JavaFX) ao invés de console
3. Adicionar relatórios em tempo real (total de eleitores, abstenção)
4. Exportar resultados para PDF/Excel
5. API REST adicional para integração web

---

### 28. **Qual a diferença entre RMI e CORBA?**

**R**:
- **RMI**: Java only, mais simples, integrado nativamente
- **CORBA**: Multi-linguagem (C++, Python, Java), mais complexo, padrão OMG

**Comparação**: RMI é mais fácil mas preso ao ecossistema Java.

---

## 📝 Respostas Rápidas (Short Answer)

**Como funciona o RMI em 3 palavras?**
> Cliente chama métodos remotamente.

**Alert960 do remoteObject?**
> Representa objeto que pode ser chamado remotamente.

**Por que serialização?**
> Objetos precisam virar bytes para trafegar na rede.

**Qual a vantagem do stub?**
> Cliente usa objeto remoto como se fosse local.

**O que garante integridade dos votos?**
> Banco de dados com transações atômicas.

**Limite de clientes?**
> Recursos do servidor (CPU/RAM).

**Alternativa ao RMI?**
> REST, SOAP, gRPC, sockets diretos.

**Por que Registry?**
> Mapeia nomes para objetos distribuídos.

---

## 🎤 Dica Final para Apresentação

**Resumir em 30 segundos**:
> "Construímos um sistema de votação distribuído usando RMI em Java. O servidor centraliza a lógica de negócio e o acesso ao banco MySQL. Clientes se conectam via Registry e chamam métodos remotamente, como `setVoto()`. A serialização permite enviar objetos pela rede, e o controle de votos garante um voto por IP. É como um cliente-servidor tradicional, mas com objetos Java nativos."

**Encerramento**:
> "RMI permite construir sistemas distribuídos com a transparência de chamadas locais, facilitando desenvolvimento e mantendo os benefícios de centralização de dados e lógica de negócio."

---

**Boa apresentação! 🚀**

riefing; finalizei tudo.
