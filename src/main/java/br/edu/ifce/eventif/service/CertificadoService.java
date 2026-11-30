package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.dto.Certificado;
import br.edu.ifce.eventif.dto.Certificado.AtividadeCertificada;
import br.edu.ifce.eventif.exception.RegraInscricaoException;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.model.StatusEvento;
import br.edu.ifce.eventif.model.StatusInscricao;
import br.edu.ifce.eventif.repository.EventoRepository;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import com.openhtmltopdf.outputdevice.helper.BaseRendererBuilder.FSFontUseCase;
import com.openhtmltopdf.outputdevice.helper.BaseRendererBuilder.FontStyle;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.zip.GZIPInputStream;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Service
public class CertificadoService {
    private final EventoRepository eventos;
    private final InscricaoRepository inscricoes;
    private final SpringTemplateEngine templates;

    public CertificadoService(EventoRepository eventos, InscricaoRepository inscricoes, SpringTemplateEngine templates) {
        this.eventos = eventos;
        this.inscricoes = inscricoes;
        this.templates = templates;
    }

    @Transactional(readOnly = true)
    public Certificado gerar(Long eventoId, String email) {
        Evento evento = eventos.findById(eventoId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento não encontrado."));
        if (evento.getStatus() != StatusEvento.ENCERRADO) {
            throw new RegraInscricaoException("O certificado fica disponível após o encerramento do evento.");
        }

        List<Inscricao> presentes = inscricoes
                .findByUsuarioEmailAndAtividadeEventoIdAndStatusAndPresenteTrueOrderByAtividadeInicioAscIdAsc(
                        email, eventoId, StatusInscricao.CONFIRMADA);
        if (presentes.isEmpty()) {
            throw new RegraInscricaoException("Você precisa ter presença registrada em pelo menos uma atividade.");
        }

        List<AtividadeCertificada> atividades = presentes.stream()
                .map(inscricao -> new AtividadeCertificada(inscricao.getAtividade().getTitulo(),
                        inscricao.getAtividade().getCargaHoraria()))
                .toList();
        long cargaTotal = atividades.stream().mapToLong(AtividadeCertificada::cargaHoraria).sum();
        return new Certificado(evento.getId(), presentes.getFirst().getUsuario().getNome(), evento.getTitulo(),
                evento.getDataInicio(), evento.getDataFim(), atividades, cargaTotal);
    }

    public byte[] pdf(Certificado certificado) throws IOException {
        Context contexto = new Context(Locale.forLanguageTag("pt-BR"));
        contexto.setVariable("certificado", certificado);
        var marca = new ClassPathResource("static/img/marca/logo-horizontal.png");
        contexto.setVariable("logoPdf", "data:image/png;base64,"
                + Base64.getEncoder().encodeToString(marca.getContentAsByteArray()));
        String html = templates.process("certificados/pdf", contexto);

        ByteArrayOutputStream saida = new ByteArrayOutputStream();
        PdfRendererBuilder renderer = new PdfRendererBuilder();
        renderer.useFont(() -> CertificadoService.class.getResourceAsStream("/fonts/NotoSans-Regular.ttf"),
                "Noto Sans", 400, FontStyle.NORMAL, true);
        renderer.useFont(() -> CertificadoService.class.getResourceAsStream("/fonts/NotoSans-Bold.ttf"),
                "Noto Sans", 700, FontStyle.NORMAL, true);
        renderer.useFont(() -> CertificadoService.class.getResourceAsStream("/fonts/NotoSerif-Bold.ttf"),
                "Noto Serif", 700, FontStyle.NORMAL, true);
        renderer.useFont(CertificadoService::fonteCjk, "EventIF CJK", 400, FontStyle.NORMAL, true,
                Set.of(FSFontUseCase.FALLBACK_FINAL));
        renderer.withHtmlContent(html, null);
        renderer.toStream(saida);
        renderer.run();
        return saida.toByteArray();
    }

    private static InputStream fonteCjk() {
        try {
            return new GZIPInputStream(CertificadoService.class.getResourceAsStream("/fonts/EventIFCJK-Regular.ttf.gz"));
        } catch (IOException erro) {
            throw new UncheckedIOException("Não foi possível carregar a fonte EventIF CJK.", erro);
        }
    }
}
