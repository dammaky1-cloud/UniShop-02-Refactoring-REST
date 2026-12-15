package tn.unishop.dao;

import tn.unishop.model.Produit;
import tn.unishop.model.ProduitVerrouille;
import tn.unishop.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProduitDAO {
    private static final String SELECT = "SELECT id, nom, description, prix, categorie, stock FROM Produit";

    public List<Produit> lister() throws SQLException {
        List<Produit> produits = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(SELECT + " ORDER BY nom"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) produits.add(map(rs));
        }
        return produits;
    }

    public List<Produit> rechercher(String terme) throws SQLException {
        List<Produit> produits = new ArrayList<>();
        String sql = SELECT + " WHERE nom LIKE ? OR categorie LIKE ? ORDER BY nom";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            String pattern = "%" + terme.trim() + "%";
            ps.setString(1, pattern); ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) produits.add(map(rs)); }
        }
        return produits;
    }

    public Optional<Produit> trouverParId(int id) throws SQLException {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(SELECT + " WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); }
        }
    }

    public Optional<ProduitVerrouille> verrouiller(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT prix, stock FROM Produit WHERE id = ? FOR UPDATE")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(new ProduitVerrouille(rs.getBigDecimal("prix"), rs.getInt("stock"))) : Optional.empty();
            }
        }
    }

    public boolean diminuerStock(Connection c, int id, int quantite) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE Produit SET stock = stock - ? WHERE id = ? AND stock >= ?")) {
            ps.setInt(1, quantite); ps.setInt(2, id); ps.setInt(3, quantite);
            return ps.executeUpdate() == 1;
        }
    }

    private Produit map(ResultSet rs) throws SQLException {
        return new Produit(rs.getInt("id"), rs.getString("nom"), rs.getString("description"), rs.getBigDecimal("prix"), rs.getString("categorie"), rs.getInt("stock"));
    }
}
