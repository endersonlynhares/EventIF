package br.edu.ifce.eventif.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import br.edu.ifce.eventif.dto.Certificado;
import br.edu.ifce.eventif.dto.Certificado.AtividadeCertificada;
import br.edu.ifce.eventif.exception.RegraInscricaoException;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.StatusEvento;
import br.edu.ifce.eventif.repository.EventoRepository;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

class CertificadoServiceTest {
    private final EventoRepository eventos = mock(EventoRepository.class);
    private final InscricaoRepository inscricoes = mock(InscricaoRepository.class);

    @Test
    void recusaCertificadoSeEventoAindaEstaPublicado() {
        Evento evento = mock(Evento.class);
        when(eventos.findById(1L)).thenReturn(Optional.of(evento));
        when(evento.getStatus()).thenReturn(StatusEvento.PUBLICADO);

        assertThatThrownBy(() -> service().gerar(1L, "aluno@eventif.local"))
                .isInstanceOf(RegraInscricaoException.class)
                .hasMessageContaining("após o encerramento");
    }

    @Test
    void recusaCertificadoSeParticipanteNaoTemPresenca() {
        Evento evento = mock(Evento.class);
        when(eventos.findById(1L)).thenReturn(Optional.of(evento));
        when(evento.getStatus()).thenReturn(StatusEvento.ENCERRADO);

        assertThatThrownBy(() -> service().gerar(1L, "aluno@eventif.local"))
                .isInstanceOf(RegraInscricaoException.class)
                .hasMessageContaining("presença registrada");
    }

    @Test
    void geraPdfComAcentosAtividadesECargaHoraria() throws IOException {
        String nome = "João & Nguyễn Łukasz Αλέξανδρος Кирилл 李 日本語 さくら 한글";
        var certificado = new Certificado(1L, nome, "Jornada Acadêmica",
                LocalDate.of(2026, 11, 24), LocalDate.of(2026, 11, 25),
                List.of(new AtividadeCertificada("Oficina de Programação", 3)), 3);

        byte[] pdf = service().pdf(certificado);

        try (var documento = Loader.loadPDF(pdf)) {
            assertThat(documento.getNumberOfPages()).isEqualTo(1);
            assertThat(documento.getPage(0).getResources().getXObjectNames()).isNotEmpty();
            String texto = new PDFTextStripper().getText(documento);
            assertThat(texto.replaceAll("\\s+", "")).contains(nome.replace(" ", ""));
            assertThat(texto).contains("IFCE Campus Maracanaú", "Jornada Acadêmica",
                    "Oficina de Programação", "Carga horária total", "3 h");
        }
    }

    private CertificadoService service() {
        var resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCharacterEncoding(StandardCharsets.UTF_8.name());
        var templates = new SpringTemplateEngine();
        templates.setTemplateResolver(resolver);
        return new CertificadoService(eventos, inscricoes, templates);
    }
}
