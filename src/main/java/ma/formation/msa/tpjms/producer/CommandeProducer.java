package ma.formation.msa.tpjms.producer;

import ma.formation.msa.tpjms.model.Commande;
import ma.formation.msa.tpjms.model.LotProduits;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

@Service
public class CommandeProducer {

    private static final Logger log = LoggerFactory.getLogger(CommandeProducer.class);

    private final JmsTemplate queueTemplate;
    private final JmsTemplate topicTemplate;
    private final String queueCommandes;
    private final String queueProduits;
    private final String topicNotifications;

    public CommandeProducer(
            @Qualifier("queueJmsTemplate") JmsTemplate queueTemplate,
            @Qualifier("topicJmsTemplate") JmsTemplate topicTemplate,
            @Value("${app.queue.commandes}") String queueCommandes,
            @Value("${app.queue.produits}") String queueProduits,
            @Value("${app.topic.notifications}") String topicNotifications) {
        this.queueTemplate = queueTemplate;
        this.topicTemplate = topicTemplate;
        this.queueCommandes = queueCommandes;
        this.queueProduits = queueProduits;
        this.topicNotifications = topicNotifications;
    }

    public void envoyerCommande(Commande commande) {
        queueTemplate.convertAndSend(queueCommandes, commande);
        log.info("Commande {} envoyée sur {}", commande.id(), queueCommandes);
    }

    public void envoyerProduits(LotProduits lot) {
        queueTemplate.convertAndSend(queueProduits, lot);
        log.info("Lot de {} produits envoyé sur {}", lot.produits().size(), queueProduits);
    }

    public void envoyerNotification(String message) {
        topicTemplate.convertAndSend(topicNotifications, message);
        log.info("Notification publiée sur {}", topicNotifications);
    }
}
