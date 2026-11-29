package br.edu.ifce.eventif.dto;

import br.edu.ifce.eventif.model.Evento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public record EventoForm(
        @NotBlank(message = "Informe o título.") @Size(max = 160, message = "Use até 160 caracteres.") String titulo,
        @NotBlank(message = "Informe a descrição.") @Size(max = 6000, message = "Use até 6.000 caracteres.") String descricao,
        @NotBlank(message = "Informe o local.") @Size(max = 200, message = "Use até 200 caracteres.") String local,
        @NotNull(message = "Informe a data inicial.") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
        @NotNull(message = "Informe a data final.") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
        @NotNull(message = "Selecione uma categoria.") Long categoriaId
) {
    public static EventoForm de(Evento evento) {
        return new EventoForm(evento.getTitulo(), evento.getDescricao(), evento.getLocal(),
                evento.getDataInicio(), evento.getDataFim(), evento.getCategoria().getId());
    }
}
