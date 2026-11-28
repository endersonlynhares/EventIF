package br.edu.ifce.eventif.dto;

import java.util.List;

public record ListaPresenca(String evento, String atividade, List<Linha> linhas) {
    public record Linha(Long id, String nome, String email, boolean confirmada, boolean presente) {}

    public boolean temConfirmados() {
        return linhas.stream().anyMatch(Linha::confirmada);
    }

    public List<Long> presentes() {
        return linhas.stream().filter(Linha::presente).map(Linha::id).toList();
    }
}
