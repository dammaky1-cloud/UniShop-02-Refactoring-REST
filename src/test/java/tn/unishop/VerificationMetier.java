package tn.unishop;
import tn.unishop.dao.*;
import tn.unishop.model.*;
import tn.unishop.service.*;
import tn.unishop.exception.ErreurMetier;
import tn.unishop.util.TransactionManager;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

/** Tests autonomes, sans serveur ni dépendance de test externe. */
public final class VerificationMetier {
    @FunctionalInterface interface Test { void run() throws Exception; }
    static void check(boolean b, String message) { if(!b) throw new AssertionError(message); }
    static void erreur(ErreurMetier.Type type, Test test) throws Exception {
        try { test.run(); throw new AssertionError("Erreur attendue"); }
        catch(ErreurMetier e) { check(e.getType()==type,"Type erreur incorrect"); }
    }
    static final DemandeCommande OK = new DemandeCommande(" Client Test ","test@example.org",4,2);
    static class Scenario {
        final List<String> traces = new ArrayList<>();
        boolean absent, manque, echecLigne, echecStock;
        final Connection connexion = (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),new Class<?>[]{Connection.class},(o,m,a)->{
            switch(m.getName()) {
                case "setAutoCommit": check(Boolean.FALSE.equals(a[0]),"Transaction attendue"); traces.add("begin"); break;
                case "commit": case "rollback": case "close": traces.add(m.getName()); break;
                default: throw new UnsupportedOperationException(m.getName());
            } return null;
        });
        void memeConnexion(Connection c) { check(c==connexion,"Connexion transactionnelle différente"); }
        final ProduitDAO produits = new ProduitDAO() {
            @Override public Optional<ProduitVerrouille> verrouiller(Connection c,int id) { memeConnexion(c); traces.add("lock"); return absent?Optional.empty():Optional.of(new ProduitVerrouille(new BigDecimal("119.50"),manque?1:18)); }
            @Override public boolean diminuerStock(Connection c,int id,int q) { memeConnexion(c); check(id==4 && q==2,"Stock incorrect"); traces.add("stock"); return !echecStock; }
            @Override public Optional<Produit> trouverParId(int id) { return id==4?Optional.of(new Produit(4,"Casque","",new BigDecimal("119.50"),"Audio",18)):Optional.empty(); }
            @Override public List<Produit> lister() { traces.add("liste"); return List.of(trouverParId(4).orElseThrow()); }
            @Override public List<Produit> rechercher(String q) { traces.add("recherche:"+q); return lister(); }
        };
        final ClientDAO clients = new ClientDAO() {
            @Override public int inserer(Connection c,String nom,String email) { memeConnexion(c); check(nom.equals("Client Test"),"Nom non normalisé"); traces.add("client"); return 7; }
        };
        final CommandeDAO commandes = new CommandeDAO() {
            @Override public int inserer(Connection c,int clientId,BigDecimal total) { memeConnexion(c); check(clientId==7 && total.compareTo(new BigDecimal("239.00"))==0,"Commande incorrecte"); traces.add("commande"); return 9; }
            @Override public void insererLigne(Connection c,int id,int p,int q,BigDecimal prix) throws SQLException { memeConnexion(c); check(id==9 && p==4 && q==2 && prix.compareTo(new BigDecimal("119.50"))==0,"Ligne incorrecte"); traces.add("ligne"); if(echecLigne) throw new SQLException("Erreur simulée"); }
        };
        final CommandeService service = new CommandeService(produits,clients,commandes,new TransactionManager(()->connexion));
        void sequence(String... noms) { check(traces.equals(List.of(noms)),"Séquence obtenue : "+traces); }
    }
    public static void calcul() { check(CalculateurPrix.calculer(new BigDecimal("119.50"),2).equals(new BigDecimal("239.00")),"Total exact"); }
    public static void depassement() throws Exception { erreur(ErreurMetier.Type.VALIDATION,()->CalculateurPrix.calculer(new BigDecimal("99999999.99"),2)); }
    public static void validation() throws Exception {
        Scenario s = new Scenario();
        for(DemandeCommande d: List.of(new DemandeCommande("","test@example.org",4,2),new DemandeCommande("Nom","invalide",4,2),new DemandeCommande("Nom","test@example.org",4,0),new DemandeCommande("Nom","test@example.org",0,1),new DemandeCommande("x".repeat(121),"test@example.org",4,1))) erreur(ErreurMetier.Type.VALIDATION,()->s.service.creer(d));
        s.sequence();
    }
    public static void succes() throws Exception { Scenario s=new Scenario(); var c=s.service.creer(OK); check(c.id()==9 && c.statut().equals("EN_ATTENTE"),"Résultat commande"); s.sequence("begin","lock","client","commande","ligne","stock","commit","close"); }
    public static void stockInsuffisant() throws Exception { Scenario s=new Scenario(); s.manque=true; erreur(ErreurMetier.Type.CONFLIT,()->s.service.creer(OK)); s.sequence("begin","lock","rollback","close"); }
    public static void absent() throws Exception { Scenario s=new Scenario(); s.absent=true; erreur(ErreurMetier.Type.INTROUVABLE,()->s.service.creer(OK)); s.sequence("begin","lock","rollback","close"); }
    public static void rollbackSql() throws Exception { Scenario s=new Scenario(); s.echecLigne=true; try { s.service.creer(OK); throw new AssertionError("SQLException attendue"); } catch(SQLException expected) { } s.sequence("begin","lock","client","commande","ligne","rollback","close"); }
    public static void rollbackStock() throws Exception { Scenario s=new Scenario(); s.echecStock=true; erreur(ErreurMetier.Type.CONFLIT,()->s.service.creer(OK)); s.sequence("begin","lock","client","commande","ligne","stock","rollback","close"); }
    public static void catalogue() throws Exception { Scenario s=new Scenario(); var service=new ProduitService(s.produits); check(service.rechercher(" ").size()==1,"Liste vide"); check(service.rechercher(" Casque ").size()==1,"Recherche vide"); check(service.trouverParId(4).getNom().equals("Casque"),"Produit incorrect"); erreur(ErreurMetier.Type.INTROUVABLE,()->service.trouverParId(5)); erreur(ErreurMetier.Type.VALIDATION,()->service.trouverParId(0)); s.sequence("liste","recherche:Casque","liste"); }
    public static void main(String[] args) throws Exception {
        String[] noms={"Calcul exact","Montant maximum","Validation avant transaction","Commande et commit","Stock insuffisant","Produit absent","Rollback erreur SQL","Rollback stock","Catalogue et recherche"};
        Test[] tests={VerificationMetier::calcul,VerificationMetier::depassement,VerificationMetier::validation,VerificationMetier::succes,VerificationMetier::stockInsuffisant,VerificationMetier::absent,VerificationMetier::rollbackSql,VerificationMetier::rollbackStock,VerificationMetier::catalogue};
        for(int i=0;i<tests.length;i++){ tests[i].run(); System.out.println("PASS - "+noms[i]); }
        System.out.println(tests.length+" tests PASS (DAO/connexion simulés, aucun MySQL réel)");
    }
}
