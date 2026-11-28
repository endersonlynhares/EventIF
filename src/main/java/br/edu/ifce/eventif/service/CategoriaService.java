package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.model.Categoria;
import br.edu.ifce.eventif.repository.CategoriaRepository;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CategoriaService {
    private final CategoriaRepository categorias;

    public CategoriaService(CategoriaRepository categorias) {
        this.categorias = categorias;
    }

    @Transactional(readOnly = true)
    public List<Categoria> listar() {
        return categorias.findAllByOrderByNomeAscIdAsc();
    }

    @Transactional(readOnly = true)
    public Categoria buscar(Long id) {
        return categorias.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria não encontrada."));
    }

    @Transactional
    public void salvar(Long id, String nome) {
        try {
            if (id == null) {
                categorias.save(new Categoria(nome.strip()));
            } else {
                buscar(id).renomear(nome.strip());
            }
            categorias.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("Já existe uma categoria com este nome.", e);
        }
    }

    @Transactional
    public void excluir(Long id) {
        Categoria categoria = buscar(id);
        try {
            categorias.delete(categoria);
            categorias.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("Troque a categoria dos eventos vinculados antes de excluí-la.", e);
        }
    }
}
