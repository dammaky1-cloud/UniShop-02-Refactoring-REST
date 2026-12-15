package tn.unishop.model;
import java.math.BigDecimal;

/** Vue métier d'une commande mono-produit, sans données personnelles. */
public record Commande(int id, int clientId, int produitId, int quantite,
                       BigDecimal prixUnitaire, BigDecimal montantTotal, String statut) { }
