# TP 12 — Service SOAP avec Apache CXF

Projet Maven Java 17 qui met en pratique JAX-WS, JAXB, la génération de WSDL par code, un client Java et WS-Security UsernameToken.

## Prérequis

- JDK 17+
- Maven 3.8+
- Port TCP 8080 libre

## Compiler et démarrer

```bash
mvn clean package
mvn exec:java -Dexec.mainClass=com.acme.cxf.SecureServer
```

Le serveur expose les deux endpoints sur le même bus CXF :

| Endpoint | Accès | WSDL |
|---|---|---|
| `/services/hello` | Non authentifié (démonstration) | `http://localhost:8080/services/hello?wsdl` |
| `/services/hello-secure` | SOAP UsernameToken | `http://localhost:8080/services/hello-secure?wsdl` |

Les opérations `SayHello` et `FindPerson` sont déclarées dans `HelloService`. La seconde retourne un objet `Person` sérialisé par JAXB. Les données sont une maquette en mémoire.

## Client Java

Dans un second terminal :

```bash
mvn exec:java -Dexec.mainClass=com.acme.cxf.client.HelloClient
mvn exec:java -Dexec.mainClass=com.acme.cxf.client.HelloClient -Dexec.args="http://localhost:8080/services/hello-secure"
```

Identifiants locaux pour l’endpoint sécurisé : `student` / `secret123`.

Dans SoapUI, créez un projet SOAP en important l’un des WSDL ci-dessus. Pour l’endpoint sécurisé, configurez WS-Security → UsernameToken avec l’utilisateur `student`, le mot de passe `secret123` et le type `Text`. Une requête sans token doit être refusée par WSS4J.

## Sécurité

Les identifiants sont uniquement des valeurs de démonstration locales. `PasswordText` sur HTTP n’est pas adapté à un environnement partagé ou de production : utilisez HTTPS, externalisez les secrets et préférez une stratégie de mot de passe digest ainsi que la signature/chiffrement des messages.

## Structure

```text
src/main/java/com/acme/cxf/
├── Server.java
├── SecureServer.java
├── api/HelloService.java
├── client/HelloClient.java
├── impl/HelloServiceImpl.java
├── model/Person.java
└── security/UTPasswordCallback.java
```
