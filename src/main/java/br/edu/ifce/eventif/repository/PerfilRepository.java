package br.edu.ifce.eventif.repository;

import br.edu.ifce.eventif.model.Perfil;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface PerfilRepository extends JpaRepository<Perfil, Long> {
    Optional<Perfil> findByNome(String nome);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Perfil> findForUpdateByNome(String nome);
}
