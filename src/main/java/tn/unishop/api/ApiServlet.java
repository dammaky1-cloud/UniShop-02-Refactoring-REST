package tn.unishop.api;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import jakarta.servlet.http.*;
import jakarta.servlet.ServletException;
import tn.unishop.exception.ErreurMetier;
import tn.unishop.web.WebSupport;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

abstract class ApiServlet extends HttpServlet {
    protected static final ObjectMapper JSON = JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, DeserializationFeature.FAIL_ON_TRAILING_TOKENS,
                    DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
            .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
            .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS).build();
    protected abstract String methodes();
    @Override protected void service(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String methode=req.getMethod();
        if (!(methode.equals("GET") || methode.equals("HEAD") || methode.equals("OPTIONS") || (methode.equals("POST") && methodes().contains("POST")))) {
            res.setHeader("Allow",methodes()); erreur(res,405,"Méthode non autorisée."); return;
        }
        super.service(req,res);
    }
    @Override protected void doOptions(HttpServletRequest req,HttpServletResponse res) { res.setHeader("Allow",methodes()); res.setStatus(204); }
    protected void json(HttpServletResponse res,int statut,Object objet) throws IOException {
        res.setStatus(statut); res.setContentType("application/json"); res.setCharacterEncoding("UTF-8");
        JSON.writeValue(res.getWriter(),objet);
    }
    protected void erreur(HttpServletResponse res,int statut,String message) throws IOException {
        json(res,statut,Map.of("status",statut,"message",message));
    }
    protected void traiterErreur(HttpServletResponse res,Exception e) throws IOException {
        if (e instanceof ErreurMetier m) erreur(res,WebSupport.statut(m),m.getMessage());
        else if (e instanceof NumberFormatException) erreur(res,400,"Identifiant invalide.");
        else if (e instanceof JsonProcessingException) erreur(res,400,"Corps JSON invalide.");
        else if (e instanceof SQLException) { log("Erreur JDBC API",e); erreur(res,500,"Erreur de base de données."); }
        else { log("Erreur API",e); erreur(res,500,"Erreur interne."); }
    }
    protected static boolean collection(HttpServletRequest req) { return req.getPathInfo()==null || req.getPathInfo().equals("/"); }
    protected static int identifiant(HttpServletRequest req) {
        String path=req.getPathInfo();
        if(path==null || !path.matches("/[0-9]+")) throw new NumberFormatException();
        return Integer.parseInt(path.substring(1));
    }
}
