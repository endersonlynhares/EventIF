package br.edu.ifce.eventif.dto;

import jakarta.validation.constraints.Positive;
import java.util.ArrayList;
import java.util.List;

public class PresencaForm {
    private List<@Positive Long> presentes = new ArrayList<>();

    public List<Long> getPresentes() {
        return presentes;
    }

    public void setPresentes(List<Long> presentes) {
        this.presentes = presentes;
    }
}
