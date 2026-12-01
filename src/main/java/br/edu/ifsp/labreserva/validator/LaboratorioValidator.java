
package br.edu.ifsp.labreserva.validator;

import java.util.ArrayList;
import java.util.List;

import br.edu.ifsp.labreserva.model.Laboratorio;

public class LaboratorioValidator {

    public List<String> validar(Laboratorio laboratorio) {
        List<String> erros = new ArrayList<>();

        if (laboratorio == null) {
            erros.add("Laboratório não informado.");
            return erros;
        }

        if (laboratorio.getCodigo() == null
                || laboratorio.getCodigo().trim().isEmpty()
                || laboratorio.getCodigo().trim().length() > 20) {
            erros.add("Informe um código de até 20 caracteres.");
        }

        if (laboratorio.getNome() == null
                || laboratorio.getNome().trim().isEmpty()
                || laboratorio.getNome().trim().length() > 120) {
            erros.add("Informe um nome de até 120 caracteres.");
        }

        if (laboratorio.getCapacidade() <= 0) {
            erros.add("A capacidade deve ser maior que zero.");
        }

        return erros;
    }
}
