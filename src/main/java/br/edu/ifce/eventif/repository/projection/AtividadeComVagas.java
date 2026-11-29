package br.edu.ifce.eventif.repository.projection;

import br.edu.ifce.eventif.model.TipoAtividade;
import java.time.LocalDateTime;

public interface AtividadeComVagas {
    Long getId();
    String getTitulo();
    TipoAtividade getTipo();
    String getMinistrante();
    LocalDateTime getInicio();
    LocalDateTime getFim();
    int getCargaHoraria();
    long getVagasRestantes();
}
