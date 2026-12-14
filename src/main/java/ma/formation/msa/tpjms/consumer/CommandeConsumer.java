package ma.formation.msa.tpjms.consumer;

import jakarta.jms.JMSException;
import jakarta.jms.Message;
import ma.formation.msa.tpjms.model.Commande;
import ma.formation.msa.tpjms.model.LotProduits;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class CommandeConsumer {

    private static final Logger log = LoggerFactory.getLogger(CommandeConsumer.class);

    @JmsListener(destination = "${app.queue.commandes}")
    public void recevoirCommande(@Payload Commande commande, Message message) throws JMSException {
        log.info("Commande {} reçue, tentative {}", commande.id(), message.getIntProperty("JMSXDeliveryCount"));

        if (commande.montant().signum() < 0) {
            throw new IllegalArgumentException("Montant négatif interdit pour la commande " + commande.id());
        }

        log.info("Commande {} traitée pour {}", commande.id(), commande.client());
    }

    @JmsListener(destination = "${app.queue.produits}")
    public void recevoirProduits(LotProduits lot) {
        log.info("Lot de {} produits reçu : {}", lot.produits().size(), lot.produits());
    }

    @JmsListener(destination = "${app.topic.notifications}", containerFactory = "topicListenerFactory")
    public void abonneEmail(String message) {
        log.info("[Abonné Email] a reçu : {}", message);
    }

    @JmsListener(destination = "${app.topic.notifications}", containerFactory = "topicListenerFactory")
    public void abonneSms(String message) {
        log.info("[Abonné SMS] a reçu : {}", message);
    }
}
