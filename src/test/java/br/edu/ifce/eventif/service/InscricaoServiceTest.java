package br.edu.ifce.eventif.service;

import static br.edu.ifce.eventif.model.StatusInscricao.CONFIRMADA;
import static br.edu.ifce.eventif.model.StatusInscricao.LISTA_ESPERA;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.ifce.eventif.exception.RegraInscricaoException;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.model.StatusEvento;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.AtividadeRepository;
import br.edu.ifce.eventif.repository.EventoRepository;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import br.edu.ifce.eventif.repository.projection.VinculoInscricao;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Limit;
import org.springframework.web.server.ResponseStatusException;

class InscricaoServiceTest {
    private static final long EVENTO_ID = 1L;
    private static final long ATIVIDADE_ID = 2L;
    private static final long INSCRICAO_ID = 4L;
    private static final String EMAIL = "participante@eventif.local";
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-01T12:00:00Z"),
            ZoneId.of("America/Fortaleza"));
    private static final LocalDateTime AGORA = LocalDateTime.now(CLOCK);

    private final InscricaoRepository inscricoes = mock(InscricaoRepository.class);
    private final AtividadeRepository atividades = mock(AtividadeRepository.class);
    private final EventoRepository eventos = mock(EventoRepository.class);
    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final Evento evento = mock(Evento.class);
    private final Atividade atividade = mock(Atividade.class);
    private final Usuario usuario = mock(Usuario.class);
    private final InscricaoService service = new InscricaoService(inscricoes, atividades, eventos, usuarios, CLOCK);

    @BeforeEach
    void prepararAtividade() {
        when(atividades.findEventoIdById(ATIVIDADE_ID)).thenReturn(Optional.of(EVENTO_ID));
        when(eventos.findByIdForShare(EVENTO_ID)).thenReturn(Optional.of(evento));
        when(atividades.findByIdForUpdate(ATIVIDADE_ID)).thenReturn(Optional.of(atividade));
        when(usuarios.findByEmailForUpdate(EMAIL)).thenReturn(Optional.of(usuario));
        when(evento.getStatus()).thenReturn(StatusEvento.PUBLICADO);
        when(atividade.getId()).thenReturn(ATIVIDADE_ID);
        when(atividade.getInicio()).thenReturn(AGORA.plusHours(1));
        when(atividade.getFim()).thenReturn(AGORA.plusHours(2));
        when(atividade.getVagas()).thenReturn(1);
    }

    @Test
    void recusaInscricaoEmEventoNaoPublicado() {
        when(evento.getStatus()).thenReturn(StatusEvento.RASCUNHO);

        assertThatThrownBy(() -> service.inscrever(ATIVIDADE_ID, EMAIL))
                .isInstanceOf(RegraInscricaoException.class)
                .hasMessageContaining("eventos publicados");
        verify(inscricoes, never()).save(any());
    }

    @Test
    void recusaInscricaoDuplicada() {
        when(inscricoes.existsByUsuarioAndAtividade(usuario, atividade)).thenReturn(true);

        assertThatThrownBy(() -> service.inscrever(ATIVIDADE_ID, EMAIL))
                .isInstanceOf(RegraInscricaoException.class)
                .hasMessageContaining("já solicitou");
        verify(inscricoes, never()).save(any());
    }

    @Test
    void entraNaFilaSeAsVagasEstiveremPreenchidas() {
        when(inscricoes.countByAtividadeIdAndStatus(ATIVIDADE_ID, CONFIRMADA)).thenReturn(1L);

        assertThat(service.inscrever(ATIVIDADE_ID, EMAIL)).isEqualTo(LISTA_ESPERA);
        ArgumentCaptor<Inscricao> registro = ArgumentCaptor.forClass(Inscricao.class);
        verify(inscricoes).save(registro.capture());
        assertThat(registro.getValue().getStatus()).isEqualTo(LISTA_ESPERA);
        assertThat(registro.getValue().isPresente()).isFalse();
    }

    @Test
    void recusaInscricaoComHorariosSobrepostos() {
        when(inscricoes.existsByUsuarioAndAtividadeInicioBeforeAndAtividadeFimAfter(
                usuario, AGORA.plusHours(2), AGORA.plusHours(1))).thenReturn(true);

        assertThatThrownBy(() -> service.inscrever(ATIVIDADE_ID, EMAIL))
                .isInstanceOf(RegraInscricaoException.class)
                .hasMessageContaining("nesse horário");
        verify(inscricoes, never()).save(any());
    }

    @Test
    void recusaCancelamentoNoHorarioDeInicio() {
        prepararCancelamento();
        when(atividade.getInicio()).thenReturn(AGORA);

        assertThatThrownBy(() -> service.cancelar(INSCRICAO_ID, EMAIL))
                .isInstanceOf(RegraInscricaoException.class)
                .hasMessageContaining("antes do início");
        verify(inscricoes, never()).delete(any());
    }

    @Test
    void promovePrimeiroDaFilaAoCancelarInscricaoConfirmada() {
        Inscricao cancelada = prepararCancelamento();
        Inscricao proxima = new Inscricao(mock(Usuario.class), atividade, AGORA.minusHours(1), LISTA_ESPERA);
        when(inscricoes.findByAtividadeIdAndStatusOrderByDataHoraAscIdAsc(ATIVIDADE_ID, LISTA_ESPERA, Limit.of(1)))
                .thenReturn(List.of(proxima));

        service.cancelar(INSCRICAO_ID, EMAIL);

        var ordem = inOrder(eventos, atividades, inscricoes);
        ordem.verify(eventos).findByIdForShare(EVENTO_ID);
        ordem.verify(atividades).findByIdForUpdate(ATIVIDADE_ID);
        ordem.verify(inscricoes).findByIdAndUsuarioEmail(INSCRICAO_ID, EMAIL);
        ordem.verify(inscricoes).delete(cancelada);
        assertThat(proxima.getStatus()).isEqualTo(CONFIRMADA);
    }

    @Test
    void preencheSomenteVagasLivresAposAmpliacao() {
        when(atividade.getEvento()).thenReturn(evento);
        when(atividade.getVagas()).thenReturn(3);
        when(inscricoes.countByAtividadeIdAndStatus(ATIVIDADE_ID, CONFIRMADA)).thenReturn(1L);
        Inscricao primeira = new Inscricao(mock(Usuario.class), atividade, AGORA.minusHours(2), LISTA_ESPERA);
        Inscricao segunda = new Inscricao(mock(Usuario.class), atividade, AGORA.minusHours(1), LISTA_ESPERA);
        when(inscricoes.findByAtividadeIdAndStatusOrderByDataHoraAscIdAsc(ATIVIDADE_ID, LISTA_ESPERA, Limit.of(2)))
                .thenReturn(List.of(primeira, segunda));

        service.preencherVagas(atividade);

        assertThat(primeira.getStatus()).isEqualTo(CONFIRMADA);
        assertThat(segunda.getStatus()).isEqualTo(CONFIRMADA);
    }

    @Test
    void naoCancelaInscricaoAlheia() {
        assertThatThrownBy(() -> service.cancelar(INSCRICAO_ID, EMAIL))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("404");
        verify(inscricoes, never()).delete(any());
    }

    private Inscricao prepararCancelamento() {
        Inscricao inscricao = new Inscricao(usuario, atividade, AGORA.minusHours(2), CONFIRMADA);
        VinculoInscricao vinculo = mock(VinculoInscricao.class);
        when(vinculo.getEventoId()).thenReturn(EVENTO_ID);
        when(vinculo.getAtividadeId()).thenReturn(ATIVIDADE_ID);
        when(inscricoes.findVinculoDaInscricao(INSCRICAO_ID, EMAIL)).thenReturn(Optional.of(vinculo));
        when(inscricoes.findByIdAndUsuarioEmail(INSCRICAO_ID, EMAIL)).thenReturn(Optional.of(inscricao));
        return inscricao;
    }
}
