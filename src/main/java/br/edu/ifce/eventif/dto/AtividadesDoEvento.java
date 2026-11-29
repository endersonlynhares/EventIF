package br.edu.ifce.eventif.dto;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Evento;
import java.util.List;

public record AtividadesDoEvento(Evento evento, List<Atividade> atividades) {}
