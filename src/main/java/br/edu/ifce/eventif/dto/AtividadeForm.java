package br.edu.ifce.eventif.dto;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.TipoAtividade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

public record AtividadeForm(
        @NotBlank(message = "Informe o título.") @Size(max = 160, message = "Use até 160 caracteres.") String titulo,
        @NotNull(message = "Selecione o tipo.") TipoAtividade tipo,
        @NotBlank(message = "Informe o ministrante.") @Size(max = 160, message = "Use até 160 caracteres.") String ministrante,
        @NotNull(message = "Informe a data e a hora inicial.") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
        @NotNull(message = "Informe a data e a hora final.") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim,
        @NotNull(message = "Informe a carga horária.") @Positive(message = "Informe uma carga horária positiva.") Integer cargaHoraria,
        @NotNull(message = "Informe o total de vagas.") @Positive(message = "Informe um total de vagas positivo.") Integer vagas
) {
    public static AtividadeForm de(Atividade atividade) {
        return new AtividadeForm(atividade.getTitulo(), atividade.getTipo(), atividade.getMinistrante(),
                atividade.getInicio(), atividade.getFim(), atividade.getCargaHoraria(), atividade.getVagas());
    }
}
