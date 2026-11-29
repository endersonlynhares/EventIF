package br.edu.ifce.eventif.repository;

import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.StatusEvento;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EventoRepository extends JpaRepository<Evento, Long> {

    @EntityGraph(attributePaths = "categoria")
    Page<Evento> findByStatus(StatusEvento status, Pageable pagina);

    @EntityGraph(attributePaths = "categoria")
    Page<Evento> findByStatusAndCategoriaId(StatusEvento status, Long categoriaId, Pageable pagina);

    @EntityGraph(attributePaths = "categoria")
    Optional<Evento> findByIdAndStatus(Long id, StatusEvento status);

    @EntityGraph(attributePaths = "categoria")
    List<Evento> findByOrganizadorEmailOrderByDataInicioDescIdDesc(String email);

    @EntityGraph(attributePaths = {"categoria", "organizador"})
    Optional<Evento> findOneById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Evento e where e.id = :id")
    Optional<Evento> findByIdForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select e from Evento e where e.id = :id")
    Optional<Evento> findByIdForShare(@Param("id") Long id);
}
