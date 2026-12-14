package ma.formation.msa.tpjms.controller;

import java.util.List;

import ma.formation.msa.tpjms.model.Commande;
import ma.formation.msa.tpjms.model.LotProduits;
import ma.formation.msa.tpjms.model.Produit;
import ma.formation.msa.tpjms.producer.CommandeProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CommandeController {

    private final CommandeProducer producer;

    public CommandeController(CommandeProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/commandes")
    public ResponseEntity<String> creerCommande(@RequestBody Commande commande) {
        if (commande.id() == null || commande.id().isBlank()
                || commande.client() == null || commande.client().isBlank() || commande.montant() == null) {
            return ResponseEntity.badRequest().body("Les champs id, client et montant sont requis.");
        }

        producer.envoyerCommande(commande);
        return ResponseEntity.accepted().body("Commande envoyée : " + commande.id());
    }

    @PostMapping("/produits")
    public ResponseEntity<String> envoyerProduits(@RequestBody List<Produit> produits) {
        if (produits.isEmpty() || produits.stream().anyMatch(produit -> produit == null
                || produit.id() == null || produit.id().isBlank()
                || produit.nom() == null || produit.nom().isBlank()
                || produit.prix() == null || produit.prix().signum() < 0)) {
            return ResponseEntity.badRequest().body("Fournir au moins un produit avec un id, un nom et un prix positif ou nul.");
        }

        producer.envoyerProduits(new LotProduits(produits));
        return ResponseEntity.accepted().body("Lot envoyé (" + produits.size() + " produits)");
    }

    @PostMapping("/notifications")
    public ResponseEntity<String> notifier(@RequestParam("message") String message) {
        if (message.isBlank()) {
            return ResponseEntity.badRequest().body("Le message est requis.");
        }

        producer.envoyerNotification(message);
        return ResponseEntity.accepted().body("Notification publiée");
    }
}
