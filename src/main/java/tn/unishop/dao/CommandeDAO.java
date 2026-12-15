package tn.unishop.dao;
import tn.unishop.model.Commande;
import tn.unishop.util.DBUtil;
import java.math.BigDecimal;
import java.sql.*;
import java.util.Optional;

/** Persistance uniquement : aucune décision métier ni commit. */
public class CommandeDAO {
    public int inserer(Connection c, int clientId, BigDecimal total) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO Commande(client_id, montant_total) VALUES (?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, clientId); ps.setBigDecimal(2, total); ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("ID commande non généré.");
                return keys.getInt(1);
            }
        }
    }
    public void insererLigne(Connection c, int commandeId, int produitId, int quantite, BigDecimal prix) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO LigneCommande(commande_id, produit_id, quantite, prix_unitaire) VALUES (?,?,?,?)")) {
            ps.setInt(1, commandeId); ps.setInt(2, produitId); ps.setInt(3, quantite); ps.setBigDecimal(4, prix);
            ps.executeUpdate();
        }
    }
    public Optional<Commande> trouverParId(int id) throws SQLException {
        String sql = "SELECT c.id,c.client_id,c.statut,c.montant_total,l.produit_id,l.quantite,l.prix_unitaire " +
                "FROM Commande c JOIN LigneCommande l ON l.commande_id=c.id WHERE c.id=?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1,id);
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next()) return Optional.empty();
                Commande commande = new Commande(r.getInt("id"),r.getInt("client_id"),r.getInt("produit_id"),r.getInt("quantite"),r.getBigDecimal("prix_unitaire"),r.getBigDecimal("montant_total"),r.getString("statut"));
                if (r.next()) throw new SQLException("Commande multi-produit non prise en charge.");
                return Optional.of(commande);
            }
        }
    }
}
