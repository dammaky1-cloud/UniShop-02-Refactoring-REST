package tn.unishop;
import org.junit.jupiter.api.Test;
class CommandeServiceTest {
    @Test void calcul() { VerificationMetier.calcul(); }
    @Test void depassement() throws Exception { VerificationMetier.depassement(); }
    @Test void validation() throws Exception { VerificationMetier.validation(); }
    @Test void succes() throws Exception { VerificationMetier.succes(); }
    @Test void stockInsuffisant() throws Exception { VerificationMetier.stockInsuffisant(); }
    @Test void produitAbsent() throws Exception { VerificationMetier.absent(); }
    @Test void rollbackSql() throws Exception { VerificationMetier.rollbackSql(); }
    @Test void rollbackStock() throws Exception { VerificationMetier.rollbackStock(); }
    @Test void catalogue() throws Exception { VerificationMetier.catalogue(); }
}
