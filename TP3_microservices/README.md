# TP3 - Microservices Spring Boot (3IDL - Developpement Oriente Service)

Deux microservices independants (a ouvrir separement dans l'IDE) :

| Service | Port | Role |
|---|---|---|
| currency-exchange-service   | 8000 | Fournit le taux de change (+ H2/JPA) |
| currency-conversion-service | 8100 | Appelle le service exchange et calcule le montant converti |

## Prerequis
JDK 8+ , Maven 3.6+, Postman

## Lancement
```
cd currency-exchange-service   && mvn clean install && mvn spring-boot:run
cd currency-conversion-service && mvn clean install && mvn spring-boot:run   # 2e terminal
```

## URLs de test
- http://localhost:8000/currency-exchange-sample/fromCurrency/USD/toCurrency/INR
- POST http://localhost:8000/currency-exchange-sample/exchange-values
- GET  http://localhost:8000/currency-exchange-sample/exchange-values
- http://localhost:8100/currency-conversion-sample/from/USD/to/INR/quantity/10
- http://localhost:8000/h2-console  (JDBC URL: jdbc:h2:mem:exchangedb, user: sa)

Importer `postman_collection.json` dans Postman.
