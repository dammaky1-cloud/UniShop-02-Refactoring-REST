package tn.unishop.service;
import tn.unishop.dao.*;
import tn.unishop.exception.ErreurMetier;
import static tn.unishop.exception.ErreurMetier.Type.*;
import tn.unishop.model.*;
import tn.unishop.util.TransactionManager;
import java.sql.SQLException;
import java.util.regex.Pattern;

/** Orchestre le cas d'utilisation partagé entre HTML et REST. */
public class CommandeService {
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private final ProduitDAO produits;
    private final ClientDAO clients;
    private final CommandeDAO commandes;
    private final TransactionManager transactions;
    public CommandeService() { this(new ProduitDAO(), new ClientDAO(), new CommandeDAO(), new TransactionManager()); }
    public CommandeService(ProduitDAO produits, ClientDAO clients, CommandeDAO commandes, TransactionManager transactions) {
        this.produits=produits; this.clients=clients; this.commandes=commandes; this.transactions=transactions;
    }
    public Commande creer(DemandeCommande demande) throws SQLException {
        valider(demande);
        return transactions.executer(c -> {
            ProduitVerrouille p = produits.verrouiller(c,demande.produitId())
                    .orElseThrow(() -> new ErreurMetier(INTROUVABLE,"Produit introuvable."));
            if (p.stock() < demande.quantite()) throw new ErreurMetier(CONFLIT,"Stock insuffisant.");
            var total = CalculateurPrix.calculer(p.prix(),demande.quantite());
            int clientId = clients.inserer(c,demande.nom().strip(),demande.email().strip());
            int id = commandes.inserer(c,clientId,total);
            commandes.insererLigne(c,id,demande.produitId(),demande.quantite(),p.prix());
            if (!produits.diminuerStock(c,demande.produitId(),demande.quantite())) throw new ErreurMetier(CONFLIT,"Stock insuffisant.");
            return new Commande(id,clientId,demande.produitId(),demande.quantite(),p.prix(),total,"EN_ATTENTE");
        });
    }
    public Commande trouverParId(int id) throws SQLException {
        if (id <= 0) throw new ErreurMetier(VALIDATION,"Identifiant invalide.");
        return commandes.trouverParId(id).orElseThrow(() -> new ErreurMetier(INTROUVABLE,"Commande introuvable."));
    }
    public static void valider(DemandeCommande d) {
        if (d == null || d.nom() == null || d.nom().isBlank() || d.nom().strip().length()>120)
            throw new ErreurMetier(VALIDATION,"Nom obligatoire (120 caractères maximum).");
        if (d.email() == null || d.email().strip().length()>180 || !EMAIL.matcher(d.email().strip()).matches())
            throw new ErreurMetier(VALIDATION,"Adresse e-mail invalide.");
        if (d.produitId() <= 0 || d.quantite() <= 0) throw new ErreurMetier(VALIDATION,"Identifiant et quantité doivent être positifs.");
    }
}
