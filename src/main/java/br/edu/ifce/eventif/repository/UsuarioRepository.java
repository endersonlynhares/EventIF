package br.edu.ifce.eventif.repository;

import br.edu.ifce.eventif.model.Usuario;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    @EntityGraph(attributePaths = "perfis")
    Optional<Usuario> findWithPerfisByEmail(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from Usuario u where u.email = :email")
    Optional<Usuario> findByEmailForUpdate(@Param("email") String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from Usuario u where u.id = :id")
    Optional<Usuario> findByIdForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select u from Usuario u
            where u.id in (select i.usuario.id from Inscricao i where i.atividade.id = :atividadeId)
            order by u.id
            """)
    List<Usuario> bloquearInscritos(@Param("atividadeId") Long atividadeId);

    @EntityGraph(attributePaths = "perfis")
    List<Usuario> findAllByOrderByNomeAscIdAsc();
}
