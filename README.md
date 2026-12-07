# Examen Systèmes Distribués Agentiques (ENSET) : bénéficiaires et virements

Micro-services Spring Boot 3.5 + Spring Cloud + Axon Framework (CQRS et Event Sourcing), Axon Server, H2, Spring AI (chatbot et MCP), Angular, Docker, GitHub Actions.

> **État de vérification** : syntaxe Java, YAML/POM, `docker compose config` et `ng build` ont été contrôlés. La compilation Maven, les tests et l'exécution du backend n'ont **pas** pu être lancés dans l'environnement qui a généré ce projet : lancez `mvn clean verify` en premier et corrigez les éventuelles erreurs.

## Modules (projet Maven multi-modules)

| Module | Port | Rôle |
|---|---|---|
| `common-api` | - | contrat partagé (vue bénéficiaire, requête Axon) |
| `discovery-service` | 8761 | Eureka |
| `config-service` | 8888 | configuration centralisée (`src/main/resources/configurations`) |
| `gateway-service` | 8080 | Spring Cloud Gateway réactif, CORS |
| `beneficiary-service` | 8081 | CQRS + Event Sourcing, règle RIB, serveur MCP |
| `transfer-service` | 8082 | CQRS + Event Sourcing, règles montant/solde/transitions, serveur MCP |
| `chat-bot-service` | 8083 | chatbot : client MCP + LLM (Ollama) |
| `frontend/` | 4200 | Angular |

Dans chaque service métier : `commands/` (agrégat Axon, contrôleur d'écriture), `events/`, `query/` (projection H2, requêtes, contrôleur de lecture), `mcp/` (outils de lecture exposés en MCP).

## Prérequis
Java 17+, Maven 3.9+, Node 22+, Docker, et pour le chatbot [Ollama](https://ollama.com) avec `ollama pull llama3.2` (ou une clé d'API, voir plus bas).

## Lancer en local
1. Axon Server : `docker run -d --name axonserver -p 8024:8024 -p 8124:8124 axoniq/axonserver`
2. `mvn clean verify` (compile et lance les tests unitaires)
3. Démarrer dans cet ordre : `discovery-service`, `config-service`, `gateway-service`, `beneficiary-service`, `transfer-service`, puis `chat-bot-service`
   (`java -jar <module>/target/<module>-1.0.0.jar` ou depuis l'IDE). Le chatbot doit démarrer **après** les deux services métier, car il se connecte à leurs serveurs MCP au démarrage.
4. Frontend : `cd frontend && npm install && npm start` puis http://localhost:4200
5. Tests d'API : `docs/requests.http`

Tout dans Docker : `docker compose up --build -d` (avec Ollama dans Docker : `docker compose --profile ollama up --build -d`).

| Interface | URL |
|---|---|
| Application | http://localhost:4200 |
| Gateway | http://localhost:8080 |
| Eureka | http://localhost:8761 |
| Axon Server | http://localhost:8024 |
| Console H2 | http://localhost:8081/h2-console (JDBC : `jdbc:h2:mem:beneficiaries`) |
| Serveurs MCP | http://localhost:8081/mcp et http://localhost:8082/mcp |

## Règles métier implémentées
- **Bénéficiaire** : nom obligatoire ; prénom obligatoire pour une personne physique ; **RIB valide** (24 chiffres, clé = 97 - ((22 premiers chiffres × 100) mod 97), simulé par la méthode privée `isRibValid`). RIB de test valide : `007780000123456789012396`.
- **Virement** : montant **strictement supérieur à 100 DH** ; **solde suffisant** (méthode privée `fetchBalance`, qui simule 50 000 DH pour tout compte) ; un virement **INSTANT** est exécuté dès sa création.
- **Transitions** : `PENDING → EXECUTED | REJECTED | CANCELED` ; les autres états sont finaux (sinon 422).
- Le service des virements vérifie que le bénéficiaire existe en l'interrogeant **via Axon Server** (requête `FindBeneficiaryByIdQuery`).


