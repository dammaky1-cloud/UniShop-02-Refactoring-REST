package tn.unishop.dao;
import java.sql.*;

public class ClientDAO {
    public int inserer(Connection c, String nom, String email) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO Client(nom,email) VALUES (?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nom); ps.setString(2, email); ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("ID client non généré.");
                return keys.getInt(1);
            }
        }
    }
}
