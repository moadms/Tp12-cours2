# TP 12 : Service SOAP avec Apache CXF (`JAX-WS`, `JAXB`, `WSDL`, `WS-Security`)

> **Cours :** Architecture Microservices : Conception, Déploiement et Orchestration  
> **Auteur :** Moad Moussaoui

---

## 🎯 Objectifs du TP

1. Concevoir un service SOAP **code-first** en Java 17 avec **Apache CXF 4.0.3** (`cxf-rt-frontend-jaxws`, `cxf-rt-transports-http-jetty`).
2. Modéliser un POJO sérialisable en XML avec **JAXB** (`Person` annoté `@XmlRootElement` et `@XmlElement`).
3. Définir le contrat **JAX-WS** (`HelloService`) et l'implémentation métier (`HelloServiceImpl`).
4. Publier le service sur un serveur Jetty embarqué (`http://localhost:8080/services/hello?wsdl`) et le consommer via un client Java (`ClientDemo`) et **SoapUI**.
5. Ajouter une couche de sécurité **WS-Security (`UsernameToken`)** via **WSS4J** (`WSS4JInInterceptor` + `UTPasswordCallback`) sur `/services/hello-secure`.
6. Valider automatiquement les endpoints non sécurisés et sécurisés via des tests d'intégration **JUnit 5**.

---

## 📁 Structure du Projet

```text
Tp12-cours2/
├── pom.xml
├── docs/images/
│   ├── 01-wsdl-cxf-hello.png
│   └── 02-soapui-ws-security.png
└── src/
    ├── main/java/com/acme/cxf/
    │   ├── Server.java                       # Publication endpoint non sécurisé (:8080/services/hello)
    │   ├── SecureServer.java                 # Publication endpoint sécurisé WS-Security (:8080/services/hello-secure)
    │   ├── api/
    │   │   └── HelloService.java             # Contrat @WebService (@WebMethod SayHello, FindPerson)
    │   ├── impl/
    │   │   └── HelloServiceImpl.java         # Implémentation métier
    │   ├── model/
    │   │   └── Person.java                   # Modèle JAXB (@XmlRootElement)
    │   ├── security/
    │   │   └── UTPasswordCallback.java       # Validation UsernameToken (student / secret123)
    │   └── client/
    │       └── ClientDemo.java               # Client JAX-WS minimal
    └── test/java/com/acme/cxf/
        └── HelloServiceIntegrationTest.java  # Tests JUnit 5 (standard + WS-Security)
```

---

## 📸 WSDL & Sécurité WS-Security

### 1. Contrat WSDL généré (`http://localhost:8080/services/hello?wsdl`)
![WSDL CXF](docs/images/01-wsdl-cxf-hello.png)

### 2. Appel sécurisé avec `UsernameToken` (`student` / `secret123`)
![SoapUI WS-Security](docs/images/02-soapui-ws-security.png)

### 3. Exécution en direct : WSDL & Tests dans Chrome / Wizdler
![WSDL Live Chrome](docs/images/03-wsdl-chrome-live.jpg)
![Wizdler Opérations](docs/images/04-wizdler-operations-live.jpg)
![Wizdler Requête FindPerson](docs/images/05-wizdler-request-findperson.png)
![Wizdler Réponse FindPerson](docs/images/06-wizdler-response-findperson.png)

---

## 🚀 Exécution & Tests

```bash
# 1. Compiler et exécuter les tests d'intégration JUnit 5 (standard + WS-Security)
mvn test

# 2. Lancer le serveur SOAP standard (http://localhost:8080/services/hello?wsdl)
mvn exec:java -Dexec.mainClass="com.acme.cxf.Server"

# 3. Lancer le serveur sécurisé WS-Security (http://localhost:8080/services/hello-secure?wsdl)
mvn exec:java -Dexec.mainClass="com.acme.cxf.SecureServer"
```
