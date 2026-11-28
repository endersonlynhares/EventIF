package br.edu.ifce.eventif.model;

public enum TipoAtividade {
    PALESTRA("Palestra"),
    MINICURSO("Minicurso"),
    OFICINA("Oficina");

    private final String rotulo;

    TipoAtividade(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
