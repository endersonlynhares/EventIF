package br.edu.ifce.eventif.dto;

import java.time.LocalDate;
import java.util.List;

public record Certificado(Long eventoId, String participante, String evento, LocalDate inicio, LocalDate fim,
        List<AtividadeCertificada> atividades, long cargaTotal) {
    public record AtividadeCertificada(String titulo, int cargaHoraria) {}
}
