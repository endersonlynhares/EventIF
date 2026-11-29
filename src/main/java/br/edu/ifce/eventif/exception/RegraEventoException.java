package br.edu.ifce.eventif.exception;

public class RegraEventoException extends RuntimeException {

    private final String campo;

    public RegraEventoException(String campo, String mensagem) {
        super(mensagem);
        this.campo = campo;
    }

    public RegraEventoException(String mensagem) {
        this(null, mensagem);
    }

    public String campo() {
        return campo;
    }
}
