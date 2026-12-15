package tn.unishop.exception;

/** Erreur attendue, indépendante du protocole HTTP. */
public final class ErreurMetier extends RuntimeException {
    public enum Type { VALIDATION, INTROUVABLE, CONFLIT }
    private final Type type;
    public ErreurMetier(Type type, String message) { super(message); this.type = type; }
    public Type getType() { return type; }
}
