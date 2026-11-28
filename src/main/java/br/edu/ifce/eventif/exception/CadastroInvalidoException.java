package br.edu.ifce.eventif.exception;

public class CadastroInvalidoException extends RuntimeException {
    private final String campo;

    public CadastroInvalidoException(String campo, String mensagem) {
        super(mensagem);
        this.campo = campo;
    }

    public String campo() {
        return campo;
    }
}
