package ma.formation.msa.tpjms.model;

import java.math.BigDecimal;

public record Commande(String id, String client, BigDecimal montant) {
}
