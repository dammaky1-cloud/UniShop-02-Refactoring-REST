package tn.unishop.api;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import tn.unishop.service.CommandeService;
import tn.unishop.model.DemandeCommande;
import tn.unishop.exception.ErreurMetier;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;

@WebServlet("/api/commandes/*")
public class CommandeApiServlet extends ApiServlet {
    private final CommandeService service = new CommandeService();
    @Override protected String methodes() { return "GET, HEAD, POST, OPTIONS"; }
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse res) throws IOException {
        if(collection(req)) { erreur(res,400,"Indiquez l'identifiant de la commande."); return; }
        try { json(res,200,service.trouverParId(identifiant(req))); }
        catch (ErreurMetier | NumberFormatException | SQLException e) { traiterErreur(res,e); }
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse res) throws IOException {
        if(!collection(req)) { res.setHeader("Allow","GET, HEAD, OPTIONS"); erreur(res,405,"POST réservé à la collection."); return; }
        String type=req.getContentType();
        if(type==null || !type.split(";",2)[0].trim().toLowerCase(Locale.ROOT).equals("application/json")) { erreur(res,415,"Content-Type application/json requis."); return; }
        byte[] contenu=req.getInputStream().readNBytes(16385);
        if(contenu.length>16384) { erreur(res,413,"Corps trop volumineux."); return; }
        try {
            var demande=JSON.readValue(contenu,DemandeCommande.class);
            var commande=service.creer(demande);
            res.setHeader("Location",req.getContextPath()+"/api/commandes/"+commande.id());
            json(res,201,commande);
        } catch (ErreurMetier | JsonProcessingException | SQLException e) { traiterErreur(res,e); }
    }
}
