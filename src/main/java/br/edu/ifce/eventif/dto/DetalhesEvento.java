package br.edu.ifce.eventif.dto;

import br.edu.ifce.eventif.model.Evento;
import java.util.List;

public record DetalhesEvento(Evento evento, List<AtividadePublica> atividades) {}
