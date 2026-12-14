# TP 2 JMS avec Spring Boot et ActiveMQ Classic

Ce projet Maven utilise Java 17, Spring Boot 4.1.2 et un broker ActiveMQ Classic externe. Le contrôleur HTTP envoie les messages avec `JmsTemplate`. Les méthodes `@JmsListener` les traitent ensuite en arrière-plan. Jackson encode les données dans des messages JMS de type texte au format JSON. La propriété JMS `_type` indique le modèle à reconstruire.

| Requête | Destination JMS | Résultat |
| --- | --- | --- |
| `POST /api/commandes` | File `jms.command` | Un seul consommateur traite chaque commande. |
| `POST /api/notifications?message=…` | Topic `notifications.topic` | Les deux abonnés actifs, Email et SMS, reçoivent chacun une copie. |
| `POST /api/produits` | File `jms.produits` | Un seul message contient la liste, représentée en JSON par le champ `produits`. |

Un statut HTTP `202 Accepted` signifie que le message a été accepté pour un traitement asynchrone. Le résultat du traitement se vérifie dans les logs de l’application ou dans la console du broker.
