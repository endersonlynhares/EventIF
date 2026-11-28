package br.edu.ifce.eventif.repository;

import br.edu.ifce.eventif.model.Categoria;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    List<Categoria> findAllByOrderByNomeAscIdAsc();

    Optional<Categoria> findByNomeIgnoreCase(String nome);
}
