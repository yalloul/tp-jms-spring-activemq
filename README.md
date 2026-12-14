# TP 2 JMS avec Spring Boot et ActiveMQ Classic

Ce projet Maven utilise Java 17, Spring Boot 4.1.2 et un broker ActiveMQ Classic externe. Le contrôleur HTTP envoie les messages avec `JmsTemplate`. Les méthodes `@JmsListener` les traitent ensuite en arrière-plan. Jackson encode les données dans des messages JMS de type texte au format JSON. La propriété JMS `_type` indique le modèle à reconstruire.

| Requête | Destination JMS | Résultat |
| --- | --- | --- |
| `POST /api/commandes` | File `jms.command` | Un seul consommateur traite chaque commande. |
| `POST /api/notifications?message=…` | Topic `notifications.topic` | Les deux abonnés actifs, Email et SMS, reçoivent chacun une copie. |
| `POST /api/produits` | File `jms.produits` | Un seul message contient la liste, représentée en JSON par le champ `produits`. |

Un statut HTTP `202 Accepted` signifie que le message a été accepté pour un traitement asynchrone. Le résultat du traitement se vérifie dans les logs de l’application ou dans la console du broker.

## 1. Démarrer le broker sur macOS

### Lancement direct sur macOS

Télécharger l’archive `.tar.gz` de la [version 6.4.0 d’ActiveMQ Classic](https://activemq.apache.org/components/classic/download/classic-06-04-00). Extraire l’archive et ouvrir le répertoire `apache-activemq-6.4.0` dans un terminal. Exécuter les commandes suivantes depuis ce répertoire avec le JDK 17 installé.

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
sed -i '' 's|tcp://0.0.0.0:61616|tcp://127.0.0.1:61616|' conf/activemq.xml
bin/activemq console
```

Laisser le terminal du broker ouvert. Accéder à la [console ActiveMQ](http://localhost:8161/admin/) avec `admin` / `admin`. Le port 61616 sert à la connexion JMS et le port 8161 à la console.

### Variante Docker de l’énoncé

Ouvrir Docker Desktop et attendre que `docker info` fonctionne dans le Terminal. Démarrer ActiveMQ Classic.

```bash
docker run -d --name activemq-tpjms \
  -p 127.0.0.1:61616:61616 \
  -p 127.0.0.1:8161:8161 \
  apache/activemq:6.4.0
```

Au prochain démarrage, réutiliser le conteneur avec `docker start activemq-tpjms`. Suivre son démarrage avec `docker logs -f activemq-tpjms`.

Via Docker Desktop, la console 6.4.0 peut répondre `403` car sa configuration par défaut limite les adresses clientes autorisées. Dans ce cas, arrêter le conteneur avec `docker stop activemq-tpjms` et utiliser le lancement direct pour la démonstration de la console. [Image Docker officielle](https://activemq.apache.org/components/classic/documentation/docker-image) · [Configuration de la console 6.4.0](https://github.com/apache/activemq/blob/activemq-6.4.0/assembly/src/release/conf/jetty-spring.properties)

## 2. Démarrer l’application

Dans IntelliJ IDEA, ouvrir le dossier `tpJms` ou son `pom.xml`, choisir le JDK 17 et exécuter la classe `TpJmsApplication`. Le fichier `application.properties` contient la configuration du broker et des destinations.

Si Maven est disponible dans le Terminal, exécuter ces commandes depuis le dossier `tpJms`.

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
mvn clean package
"$JAVA_HOME/bin/java" -jar target/tpJms-0.0.1-SNAPSHOT.jar
```

Attendre le message `Started TpJmsApplication` avant d’envoyer les requêtes.

## 3. Reproduire les quatre scénarios

Ouvrir un deuxième terminal. Chaque commande affiche les en-têtes et le corps de la réponse HTTP.

### Commande valide

```bash
curl -i http://localhost:8081/api/commandes \
  -H 'Content-Type: application/json' \
  -d '{"id":"CMD-001","client":"Alice","montant":99.90}'
```

Attendu dans les logs de l’application

```text
Commande CMD-001 reçue, tentative 1
Commande CMD-001 traitée pour Alice
```

### Commande en erreur

```bash
curl -i http://localhost:8081/api/commandes \
  -H 'Content-Type: application/json' \
  -d '{"id":"CMD-ERR","client":"Bob","montant":-5}'
```

La requête reçoit `202`, puis le consommateur rejette la commande à cause du montant négatif. La transaction JMS est annulée à chaque échec. Observer sept tentatives dans les logs, soit l’essai initial et six relivraisons. Dans la console, ouvrir **Queues**, puis **ActiveMQ.DLQ**. Le corps du message doit contenir `CMD-ERR`. Chaque nouvel envoi de cette commande ajoute un message à la DLQ. [Documentation Apache sur les relivraisons et la DLQ](https://activemq.apache.org/components/classic/documentation/message-redelivery-and-dlq-handling)

### Notification

```bash
curl -i -X POST 'http://localhost:8081/api/notifications?message=Promo%20du%20jour'
```

Les deux lignes doivent apparaître dans les logs. Leur ordre peut varier.

```text
[Abonné Email] a reçu : Promo du jour
[Abonné SMS] a reçu : Promo du jour
```

### Liste de produits

```bash
curl -i http://localhost:8081/api/produits \
  -H 'Content-Type: application/json' \
  -d '[{"id":"P-01","nom":"Clavier","prix":249.90},{"id":"P-02","nom":"Souris","prix":89.50}]'
```

Vérifier que le log `Lot de 2 produits reçu` contient les références `P-01` et `P-02`. Dans **Queues**, `jms.produits` compte un message remis au consommateur pour cet envoi. Le lot typé conserve le modèle `Produit` au moment de la désérialisation.

## 4. Points à expliquer pendant la démonstration

- Le starter `spring-boot-starter-activemq`, les propriétés `spring.activemq.*` et la file `ActiveMQ.DLQ` correspondent à ActiveMQ Classic. Le titre de l’énoncé mentionne aussi Artemis, qui utilise son propre starter et ses propres propriétés. [Référence JMS de Spring Boot](https://docs.spring.io/spring-boot/4.1/reference/messaging/jms.html)
- Le listener des commandes journalise le compteur `JMSXDeliveryCount` et traite la commande dans la même méthode. Avec deux listeners concurrents sur cette file, celui qui affiche le message brut pourrait recevoir et acquitter une commande qui resterait alors sans traitement métier.
- Chaque abonné au topic possède une seule souscription active. La notification est destinée aux abonnés connectés au moment de sa publication.
- Les files se consultent dans **Queues**, et `notifications.topic` se consulte dans **Topics**. Une file peut afficher zéro message en attente dès que son listener a terminé le traitement. Les compteurs de messages reçus et remis permettent de voir le passage du message.

Pour arrêter le TP, appuyer sur **Ctrl+C** dans le terminal de l’application, puis exécuter `docker stop activemq-tpjms`. Pour un broker lancé sans Docker, appuyer aussi sur **Ctrl+C** dans son terminal.
