package tn.unishop.service;
import tn.unishop.dao.ProduitDAO;
import tn.unishop.model.Produit;
import tn.unishop.exception.ErreurMetier;
import static tn.unishop.exception.ErreurMetier.Type.*;
import java.sql.SQLException;
import java.util.List;

public class ProduitService {
    private final ProduitDAO produits;
    public ProduitService() { this(new ProduitDAO()); }
    public ProduitService(ProduitDAO produits) { this.produits = produits; }
    public List<Produit> lister() throws SQLException { return produits.lister(); }
    public List<Produit> rechercher(String terme) throws SQLException {
        return terme == null || terme.isBlank() ? lister() : produits.rechercher(terme.trim());
    }
    public Produit trouverParId(int id) throws SQLException {
        if (id <= 0) throw new ErreurMetier(VALIDATION, "Identifiant invalide.");
        return produits.trouverParId(id).orElseThrow(() -> new ErreurMetier(INTROUVABLE,"Produit introuvable."));
    }
}
