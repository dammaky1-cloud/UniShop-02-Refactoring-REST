package tn.unishop.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import tn.unishop.service.ProduitService;
import tn.unishop.exception.ErreurMetier;
import tn.unishop.model.Produit;
import java.io.IOException;
import java.sql.SQLException;


@WebServlet("/produit")
public class DetailProduitServlet extends HttpServlet {
    private final ProduitService produitService = new ProduitService();
    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            Produit produit = produitService.trouverParId(id);
            request.setAttribute("produit", produit);
            request.getRequestDispatcher("/WEB-INF/views/detailProduit.jsp").forward(request, response);
        } catch (NumberFormatException e) { response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant invalide."); }
          catch (ErreurMetier e) { WebSupport.erreur(response,e); }
          catch (SQLException e) { throw new ServletException("Impossible de charger le produit.", e); }
    }
}
