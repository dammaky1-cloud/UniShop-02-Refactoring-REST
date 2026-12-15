package tn.unishop.service;
import java.math.BigDecimal;
import tn.unishop.exception.ErreurMetier;
import static tn.unishop.exception.ErreurMetier.Type.VALIDATION;

public final class CalculateurPrix {
    private static final BigDecimal MAX_TOTAL = new BigDecimal("99999999.99"); // DECIMAL(10,2)
    private CalculateurPrix() { }
    public static BigDecimal calculer(BigDecimal prix, int quantite) {
        if (prix == null || prix.signum() < 0 || quantite <= 0) throw new ErreurMetier(VALIDATION,"Prix ou quantité invalide.");
        BigDecimal total = prix.multiply(BigDecimal.valueOf(quantite));
        if (total.compareTo(MAX_TOTAL) > 0) throw new ErreurMetier(VALIDATION,"Montant total trop élevé.");
        return total;
    }
}
