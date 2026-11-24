# TP4 — Spring Cloud : Microservices Calculatrice avec Eureka, Gateway et OpenFeign
---

## Structure du dépôt

    calculatrice-spring-cloud/
    ├── pom.xml                       (parent — packaging pom, 4 modules)
    ├── eureka-service/               :8761  annuaire
    ├── calcul-service/               :8081  (+ :8083 pour la 2e instance)
    ├── historique-service/           :8082  client OpenFeign
    ├── gateway-service/              :8888  passerelle (Netty)
    └── docs/                         captures

## Lancement (ordre imposé)

    # 1. Annuaire
    cd eureka-service && mvn spring-boot:run

    # 2. Calcul (instance 1)
    cd calcul-service && mvn spring-boot:run

    # 3. Calcul (instance 2) — dans un second terminal
    java -jar calcul-service/target/calcul-service-0.0.1-SNAPSHOT.jar --server.port=8083

    # 4. Historique
    cd historique-service && mvn spring-boot:run

    # 5. Passerelle (en dernier)
    cd gateway-service && mvn spring-boot:run

Vérifier dans `http://localhost:8761` que `CALCUL-SERVICE` (2 instances), `HISTORIQUE-SERVICE` et `GATEWAY-SERVICE` sont UP avant de tester.

---

## Partie A — Du TP3 à Spring Cloud

### A.4 Questions de conception

**Q1. Quel composant fait la correspondance entre le nom d'un service et ses adresses, et quand est-elle mise à jour ?**

**Eureka Server** (l'annuaire). Chaque microservice s'y inscrit au démarrage sous son `spring.application.name` et envoie un **heartbeat** toutes les 30 s (configuré à 5 s dans ce TP via `eureka.instance.lease-renewal-interval-in-seconds=5`). Eureka met à jour sa table à chaque inscription / renouvellement / éviction. Quand une instance cesse d'envoyer son heartbeat, elle est retirée après `eviction-interval-timer-in-ms` (5 s dans le TP).

**Q2. Avantage et inconvénient du point d'entrée unique (passerelle) ?**

**Avantage :** le client ne connaît qu'une seule adresse (`:8888`) quel que soit le nombre de microservices ; le routage, l'authentification, le rate-limiting, les logs peuvent être centralisés dans la passerelle.  
**Inconvénient :** c'est un **point de défaillance unique** (si la passerelle tombe, plus rien n'est joignable) et un goulot d'étranglement potentiel si elle n'est pas scalable.

**Q3. Deux instances de calcul-service sur 8081 et 8083. Le client envoie 6 fois `GET :8888/calcul/somme?a=1&b=1`. Combien de requêtes chaque instance reçoit-elle ? Le client peut-il s'en apercevoir ?**

**3 requêtes chacune** (round-robin strict : 8081, 8083, 8081, 8083, 8081, 8083).  
Le client **ne peut pas** s'en apercevoir : les réponses sont identiques et la passerelle / LoadBalancer masque complètement le choix de l'instance.

### B.1 — Pourquoi Eureka peut tourner sur le même poste que les autres services ?

Parce que chaque programme tourne dans **sa propre JVM** sur **son propre port** (8761, 8081, 8083, 8082, 8888). Un conflit de port n'arrive que si deux processus tentent de binder le *même* port — ce qui n'est pas le cas ici.

---

## Partie C — Enregistrement des microservices dans Eureka

Aucune question dans le PDF, mais les points clés :

- `calcul-service` et `historique-service` reçoivent la dépendance `spring-cloud-starter-netflix-eureka-client`.
- Leur `application.properties` contient :
Ces cinq lignes forcent Eureka à publier `127.0.0.1` au lieu de l'IP de l'adaptateur VirtualBox `192.168.56.1` — sinon les appels Feign / Gateway échouent avec `Connection refused`.
- `CalculClient` devient une interface `@FeignClient(name = "CALCUL-SERVICE")`, le `RestClient` du TP3 est supprimé.
- La méthode `calculer` retourne `String` (et non `double`) car `calcul-service` répond en `text/plain` — Feign ne sait pas convertir `text/plain` en `double`, il faut parser le `String` manuellement.

---

## Partie E — La passerelle gateway-service

### Configuration des routes

`gateway-service/src/main/resources/application.properties` :

```properties
spring.application.name=gateway-service
server.port=8888

eureka.client.service-url.defaultZone=http://localhost:8761/eureka/
eureka.instance.hostname=localhost
eureka.instance.prefer-ip-address=true
eureka.instance.ip-address=127.0.0.1
spring.cloud.inetutils.ignored-interfaces=VirtualBox.*

# ⚠ Spring Cloud Gateway 5.x : préfixe spring.cloud.gateway.server.webflux
spring.cloud.gateway.server.webflux.routes[0].id=calcul-route
spring.cloud.gateway.server.webflux.routes[0].uri=lb://CALCUL-SERVICE
spring.cloud.gateway.server.webflux.routes[0].predicates[0]=Path=/calcul/**

spring.cloud.gateway.server.webflux.routes[1].id=historique-route
spring.cloud.gateway.server.webflux.routes[1].uri=lb://HISTORIQUE-SERVICE
spring.cloud.gateway.server.webflux.routes[1].predicates[0]=Path=/operations/**
