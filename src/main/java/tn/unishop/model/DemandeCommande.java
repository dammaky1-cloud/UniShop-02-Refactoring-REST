package tn.unishop.model;

/** Contrat d'entrée commun à la JSP et à l'API. */
public record DemandeCommande(String nom, String email, int produitId, int quantite) { }
