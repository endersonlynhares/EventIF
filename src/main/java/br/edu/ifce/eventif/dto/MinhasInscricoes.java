package br.edu.ifce.eventif.dto;

import br.edu.ifce.eventif.model.StatusEvento;
import java.time.LocalDateTime;
import java.util.List;

public record MinhasInscricoes(List<Linha> linhas, List<CertificadoDisponivel> certificados) {
    public record Linha(Long id, Long eventoId, String evento, StatusEvento statusEvento, String atividade,
            LocalDateTime inicio, boolean confirmada, boolean presente, boolean cancelavel) {}

    public record CertificadoDisponivel(Long eventoId, String evento) {}
}
