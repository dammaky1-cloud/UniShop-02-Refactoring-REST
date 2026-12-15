package tn.unishop.util;
import java.sql.Connection;
import java.sql.SQLException;

/** Une transaction JDBC par commande; toutes les écritures partagent la connexion. */
public class TransactionManager {
    @FunctionalInterface public interface Travail<T> { T executer(Connection c) throws SQLException; }
    @FunctionalInterface public interface Connexions { Connection ouvrir() throws SQLException; }
    private final Connexions connexions;
    public TransactionManager() { this(DBUtil::getConnection); }
    public TransactionManager(Connexions connexions) { this.connexions = connexions; }
    public <T> T executer(Travail<T> travail) throws SQLException {
        try (Connection c = connexions.ouvrir()) {
            c.setAutoCommit(false);
            try {
                T resultat = travail.executer(c);
                c.commit();
                return resultat;
            } catch (SQLException | RuntimeException | Error e) {
                try { c.rollback(); } catch (SQLException r) { e.addSuppressed(r); }
                throw e;
            }
        }
    }
}
