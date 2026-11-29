# springboot-blockchain-contract-sample

[![Java CI with Maven](https://github.com/hendisantika/springboot-blockchain-contract-sample/actions/workflows/maven.yml/badge.svg)](https://github.com/hendisantika/springboot-blockchain-contract-sample/actions/workflows/maven.yml)
![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.x-6DB33F?logo=springboot)
![web3j](https://img.shields.io/badge/web3j-3.3.1-F16822)

A sample of two Spring Boot microservices that talk to an Ethereum node through [web3j](https://github.com/web3j/web3j).
One service deploys a *transaction fee* smart contract, the other sends Ether transactions. Each time the contract
owner receives Ether, part of it is forwarded to the contract receiver as a fee.

## Architecture

```
                 POST /transaction                    GET /contract/owner
  client ───────────────────────────▶ transaction-service ─────────────────▶ contract-service
                                       (port 8081)                           (port 8080)
                                           │                                     │
                                           │  eth_sendTransaction                │  deploy Transactionfee,
                                           ▼                                     ▼  listen to new transactions
                                   ┌───────────────────────────────────────────────────┐
                                   │        Ethereum node (JSON-RPC, port 8545)        │
                                   └───────────────────────────────────────────────────┘
```

| Module                | Port   | Responsibility                                                                                                                                  |
|-----------------------|--------|-------------------------------------------------------------------------------------------------------------------------------------------------|
| `contract-service`    | `8080` | Creates an owner wallet, deploys `Transactionfee` contracts, listens to incoming transactions and runs `sendTrx` on every deployed contract. |
| `transaction-service` | `8081` | Funds the node accounts on startup and sends Ether from a node account to the contract owner.                                                  |

## Tech stack

- Java 25 (Temurin)
- Spring Boot 4.x (Spring Web)
- web3j core 3.3.1 (via `web3j-spring-boot-starter` 1.6.0, `Web3j` bean declared in `config/Web3jConfig`)
- Maven (wrapper included in each module)
- GitHub Actions and Dependabot

## Prerequisites

- JDK 25
- Maven 3.9+ (or use the bundled `./mvnw`)
- An Ethereum node with JSON-RPC enabled and unlocked accounts, for example a dev chain with Geth:

```bash
docker run -d --name ethereum -p 8545:8545 ethereum/client-go \
  --dev --http --http.addr 0.0.0.0 --http.api eth,net,web3,personal --http.corsdomain "*"
```

## Configuration

Both services read the node address from `web3j.client-address` in `src/main/resources/application.yml`.
The default value is `http://192.168.99.100:8545` (a Docker Machine IP). Point it at your own node:

```yaml
web3j:
  client-address: http://localhost:8545
```

You can also override it on the command line with `--web3j.client-address=http://localhost:8545`.
`transaction-service` also needs `contract-service.url` (default `http://localhost:8080/contract/owner`).

If the node can't be reached, both services still start. They log a warning and skip the startup funding steps.

## Build and test

```bash
# build each service
mvn -B verify -f contract-service/pom.xml
mvn -B verify -f transaction-service/pom.xml

# or build both from the root aggregator
mvn -B verify
```

## Run

```bash
cd contract-service && ./mvnw spring-boot:run -Dspring-boot.run.arguments=--web3j.client-address=http://localhost:8545
cd transaction-service && ./mvnw spring-boot:run -Dspring-boot.run.arguments=--web3j.client-address=http://localhost:8545
```

## API

### contract-service (`:8080`)

| Method | Path              | Description                                          |
|--------|-------------------|------------------------------------------------------|
| `GET`  | `/contract/owner` | Returns the address of the contract owner wallet.    |
| `POST` | `/contract`       | Deploys a new `Transactionfee` contract.             |

```bash
curl -X POST http://localhost:8080/contract -H "Content-Type: application/json" -d '{"fee": 10}'
# {"fee":10,"receiver":"0x...","address":"0x..."}
```

### transaction-service (`:8081`)

| Method | Path           | Description                                                        |
|--------|----------------|--------------------------------------------------------------------|
| `POST` | `/transaction` | Sends `amount` wei from node account `fromId` to the contract owner. |

```bash
curl -X POST http://localhost:8081/transaction -H "Content-Type: application/json" -d '{"fromId": 1, "amount": 1000000}'
# 0x<transaction-hash>
```

## CI/CD

- **GitHub Actions** (`.github/workflows/maven.yml`): builds and tests both services on JDK 25 (Temurin) through the
  root aggregator on every push and pull request to `master`. It retries transient Maven Central errors (HTTP 429/5xx)
  and submits the Maven dependency graph to GitHub.
- **Dependabot** (`.github/dependabot.yml`): weekly grouped updates for Maven (Spring, Maven plugins, web3j) and
  GitHub Actions, with labels and conventional commit prefixes.

## Author

**Hendi Santika**

- Email: hendisantika@gmail.com
- Telegram: [@hendisantika34](https://t.me/hendisantika34)
- Link: [s.id/hendisantika](https://s.id/hendisantika)
