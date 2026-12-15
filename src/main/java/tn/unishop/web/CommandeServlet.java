package tn.unishop.web;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import tn.unishop.service.*;
import tn.unishop.model.DemandeCommande;
import tn.unishop.exception.ErreurMetier;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/commande")
public class CommandeServlet extends HttpServlet {
    private final ProduitService produits = new ProduitService();
    private final CommandeService commandes = new CommandeService();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            req.setAttribute("produit",produits.trouverParId(Integer.parseInt(req.getParameter("id"))));
            req.getRequestDispatcher("/WEB-INF/views/commande.jsp").forward(req,res);
        } catch (NumberFormatException e) { res.sendError(400,"Identifiant invalide."); }
        catch (ErreurMetier e) { WebSupport.erreur(res,e); }
        catch (SQLException e) { log("Lecture produit impossible",e); res.sendError(500,"Erreur de base de données."); }
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        int produitId;
        try { produitId=Integer.parseInt(req.getParameter("produitId")); }
        catch (NumberFormatException e) { res.sendError(400,"Identifiant invalide."); return; }
        try {
            var demande = new DemandeCommande(req.getParameter("nom"),req.getParameter("email"),produitId,Integer.parseInt(req.getParameter("quantite")));
            var commande = commandes.creer(demande);
            req.setAttribute("commandeId",commande.id());
            req.setAttribute("nomClient",demande.nom().strip());
            req.getRequestDispatcher("/WEB-INF/views/confirmation.jsp").forward(req,res);
        } catch (NumberFormatException e) { res.sendError(400,"Quantité invalide."); }
        catch (ErreurMetier e) {
            if (e.getType()==ErreurMetier.Type.INTROUVABLE) { WebSupport.erreur(res,e); return; }
            try {
                req.setAttribute("erreur",e.getMessage());
                req.setAttribute("produit",produits.trouverParId(produitId));
                res.setStatus(WebSupport.statut(e));
                req.getRequestDispatcher("/WEB-INF/views/commande.jsp").forward(req,res);
            } catch (ErreurMetier ex) { WebSupport.erreur(res,ex); }
              catch (SQLException ex) { log("Lecture produit impossible",ex); res.sendError(500,"Erreur de base de données."); }
        } catch (SQLException e) { log("Création commande impossible",e); res.sendError(500,"Erreur de base de données."); }
    }
}
