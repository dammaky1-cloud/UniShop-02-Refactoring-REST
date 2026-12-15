package tn.unishop.api;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import tn.unishop.service.ProduitService;
import java.io.IOException;
import java.sql.SQLException;
import tn.unishop.exception.ErreurMetier;

@WebServlet("/api/produits/*")
public class ProduitApiServlet extends ApiServlet {
    private final ProduitService service = new ProduitService();
    @Override protected String methodes() { return "GET, HEAD, OPTIONS"; }
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse res) throws IOException {
        try {
            Object resultat = collection(req) ? service.rechercher(req.getParameter("q")) : service.trouverParId(identifiant(req));
            json(res,200,resultat);
        } catch (ErreurMetier | NumberFormatException | SQLException e) { traiterErreur(res,e); }
    }
}
