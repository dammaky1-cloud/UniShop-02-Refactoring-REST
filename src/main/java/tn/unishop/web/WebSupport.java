package tn.unishop.web;
import tn.unishop.exception.ErreurMetier;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
public final class WebSupport {
    private WebSupport() { }
    public static int statut(ErreurMetier e) {
        return switch(e.getType()) { case VALIDATION -> 400; case INTROUVABLE -> 404; case CONFLIT -> 409; };
    }
    public static void erreur(HttpServletResponse r, ErreurMetier e) throws IOException { r.sendError(statut(e),e.getMessage()); }
    public static int id(String raw) { return Integer.parseInt(raw); }
}
