package ma.formation.msa.tpjms.model;

import java.math.BigDecimal;

public record Produit(String id, String nom, BigDecimal prix) {
}
