package br.edu.ifce.eventif.repository;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.StatusInscricao;
import br.edu.ifce.eventif.repository.projection.AtividadeComVagas;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AtividadeRepository extends JpaRepository<Atividade, Long> {

    List<Atividade> findByEventoIdOrderByInicioAscIdAsc(Long eventoId);

    @EntityGraph(attributePaths = "evento")
    Optional<Atividade> findByIdAndEventoId(Long id, Long eventoId);

    @Query("select a.evento.id from Atividade a where a.id = :id")
    Optional<Long> findEventoIdById(@Param("id") Long id);

    boolean existsByEventoIdAndInicioLessThan(Long eventoId, LocalDateTime inicio);

    boolean existsByEventoIdAndFimGreaterThanEqual(Long eventoId, LocalDateTime fim);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Atividade a where a.id = :id")
    Optional<Atividade> findByIdForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Atividade a where a.id = :id and a.evento.id = :eventoId")
    Optional<Atividade> findDoEventoForUpdate(@Param("id") Long id, @Param("eventoId") Long eventoId);

    @Query("""
            select a.id as id, a.titulo as titulo, a.tipo as tipo, a.ministrante as ministrante,
                   a.inicio as inicio, a.fim as fim, a.cargaHoraria as cargaHoraria,
                   a.vagas - count(i.id) as vagasRestantes
            from Atividade a
            left join a.inscricoes i on i.status = :status
            where a.evento.id = :eventoId
            group by a
            order by a.inicio, a.id
            """)
    List<AtividadeComVagas> listarComVagas(@Param("eventoId") Long eventoId, @Param("status") StatusInscricao status);
}
