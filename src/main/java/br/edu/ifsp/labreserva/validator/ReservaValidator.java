package br.edu.ifsp.labreserva.validator;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.enums.Perfil;

public class ReservaValidator {

    private static final LocalTime HORA_ABERTURA = LocalTime.of(7, 0);
    private static final LocalTime HORA_FECHAMENTO = LocalTime.of(23, 0);
    private static final int MAX_ANTECEDENCIA_DIAS = 30;

    public List<String> validar(Reserva reserva) {
        return validar(reserva, null, false);
    }

    public List<String> validar(Reserva reserva, Perfil perfil, boolean recorrente) {
        List<String> erros = new ArrayList<>();

        if (reserva == null) {
            erros.add("A reserva não foi informada.");
            return erros;
        }

        LocalDate data = reserva.getData();

        if (data == null) {
            erros.add("Informe a data da reserva.");
        } else {
            LocalDate hoje = LocalDate.now();

            if (!data.isAfter(hoje)) {
                erros.add("A data da reserva deve ser futura.");
            }

            if (!recorrente && data.isAfter(hoje.plusDays(MAX_ANTECEDENCIA_DIAS))) {
                erros.add("A data deve estar no máximo " + MAX_ANTECEDENCIA_DIAS + " dias à frente.");
            }

            if (data.getDayOfWeek() == DayOfWeek.SATURDAY
                    || data.getDayOfWeek() == DayOfWeek.SUNDAY) {
                erros.add("A reserva deve ocorrer de segunda a sexta-feira.");
            }
        }

        LocalTime inicio = reserva.getHoraInicio();
        LocalTime fim = reserva.getHoraFim();

        if (inicio == null || fim == null) {
            erros.add("Informe o horário de início e de término.");
        } else {
            if (inicio.getMinute() != 0 || inicio.getSecond() != 0
                    || fim.getMinute() != 0 || fim.getSecond() != 0) {
                erros.add("Os horários devem ser em horas cheias.");
            }

            if (inicio.isBefore(HORA_ABERTURA) || fim.isAfter(HORA_FECHAMENTO)) {
                erros.add("O funcionamento é das 07:00 às 23:00.");
            }

            if (!fim.isAfter(inicio)) {
                erros.add("O horário final deve ser posterior ao inicial.");
            } else {
                long horas = Duration.between(inicio, fim).toHours();
                long limiteHoras = (perfil == Perfil.ALUNO) ? 2L : 4L;

                if (horas > limiteHoras) {
                    erros.add("A duração máxima para o perfil é de " + limiteHoras + " horas.");
                }
            }
        }

        if (reserva.getParticipantes() < 1) {
            erros.add("Informe pelo menos um participante.");
        }

        String finalidade = reserva.getFinalidade() != null ? reserva.getFinalidade().trim() : "";
        if (finalidade.length() < 5 || finalidade.length() > 200) {
            erros.add("A finalidade deve ter entre 5 e 200 caracteres.");
        }

        if (reserva.getLaboratorioId() == null) {
            erros.add("Selecione um laboratório.");
        }

        return erros;
    }
}