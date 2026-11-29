package br.edu.ifce.eventif.dto;

import br.edu.ifce.eventif.model.TipoAtividade;
import java.time.LocalDateTime;

public record AtividadePublica(Long id, String titulo, TipoAtividade tipo, String ministrante,
        LocalDateTime inicio, LocalDateTime fim, int cargaHoraria, long vagasRestantes) {}
