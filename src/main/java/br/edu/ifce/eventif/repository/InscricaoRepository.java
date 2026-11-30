package br.edu.ifce.eventif.repository;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.model.StatusInscricao;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.projection.VinculoInscricao;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InscricaoRepository extends JpaRepository<Inscricao, Long> {
    boolean existsByUsuarioAndAtividade(Usuario usuario, Atividade atividade);

    long countByAtividadeIdAndStatus(Long atividadeId, StatusInscricao status);

    List<Inscricao> findByAtividadeIdAndStatus(Long atividadeId, StatusInscricao status);

    List<Inscricao> findByAtividadeIdAndStatusOrderByDataHoraAscIdAsc(
            Long atividadeId, StatusInscricao status, Limit limite);

    @EntityGraph(attributePaths = {"atividade", "atividade.evento"})
    List<Inscricao> findByUsuarioEmailOrderByAtividadeInicioAscIdAsc(String email);

    @EntityGraph(attributePaths = "usuario")
    List<Inscricao> findByAtividadeIdOrderByStatusAscUsuarioNomeAscIdAsc(Long atividadeId);

    @EntityGraph(attributePaths = {"usuario", "atividade"})
    List<Inscricao> findByUsuarioEmailAndAtividadeEventoIdAndStatusAndPresenteTrueOrderByAtividadeInicioAscIdAsc(
            String email, Long eventoId, StatusInscricao status);

    Optional<Inscricao> findByIdAndUsuarioEmail(Long id, String email);

    @Query("""
            select i.atividade.evento.id as eventoId, i.atividade.id as atividadeId
            from Inscricao i
            where i.id = :id and i.usuario.email = :email
            """)
    Optional<VinculoInscricao> findVinculoDaInscricao(@Param("id") Long id, @Param("email") String email);

    boolean existsByUsuarioAndAtividadeInicioBeforeAndAtividadeFimAfter(
            Usuario usuario, LocalDateTime fim, LocalDateTime inicio);

    @Query("""
            select 1
            from Inscricao alvo, Inscricao outra, Atividade agenda
            where alvo.atividade = :atividade
              and outra.usuario = alvo.usuario
              and outra.atividade <> alvo.atividade
              and agenda = outra.atividade
              and agenda.inicio < :fim
              and agenda.fim > :inicio
            """)
    Optional<Integer> buscarSobreposicaoDosInscritos(@Param("atividade") Atividade atividade,
            @Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim, Limit limite);
}
