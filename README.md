# ModernPay Spring Boot 4 — Architecture Hexagonale & Java Moderne (17 → 25)

[![ModernPay Spring Boot 4 CI](https://github.com/batobad/modernpay-spring-boot/actions/workflows/ci.yml/badge.svg)](https://github.com/batobad/modernpay-spring-boot/actions/workflows/ci.yml)

Projet compagnon Web de [modernpay-core](https://github.com) illustrant comment intégrer un cœur métier en **Java pur (zéro framework)** au sein d'une **Architecture Hexagonale (Ports & Adapters)** avec **Spring Boot 4** et **Java 25**.

## Architecture Multi-Modules

```text
modernpay-spring-boot/
├── modernpay-domain/          # Cœur métier Java pur (Records, Sealed, Result<S, E>, Ports)
├── modernpay-infrastructure/  # Adaptateur secondaire : Persistance Spring Data JPA + H2
└── modernpay-api/             # Adaptateur primaire : API REST Spring Boot 4, DTOs Records, Pattern Matching
```

## Ce que ce projet démontre
* **Isolation stricte du domaine** : aucune annotation `@Entity`, `@Service` ou dépendance Spring dans `modernpay-domain`.
* **Séparation `@Entity` vs `record`** : traduction bidirectionnelle via `FactureJpaAdapter` et *Pattern Matching*.
* **Zéro exception pour le contrôle de flux HTTP** : mapping exhaustif de `Resultat<TransactionValidee, ErreurPaiement>` vers les codes HTTP (`200`, `402`, `409`, `422`).

## Lancement & Tests
```bash
# Exécuter tous les tests unitaires et d'intégration (MockMvc)
mvn clean test

# Démarrer l'API REST sur http://localhost:8080
mvn spring-boot:run -pl modernpay-api
```
