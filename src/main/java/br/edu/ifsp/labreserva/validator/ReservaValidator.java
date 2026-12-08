package br.edu.ifsp.labreserva.validator;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.enums.Perfil;

/**
 * Valida uma reserva e devolve TODAS as mensagens de erro de uma vez (W02).
 *
 * Existem dois níveis:
 *  - validarFormato: dados que faltam ou estão mal formados (campos vazios, horas
 *    quebradas, finalidade curta...). Na API isso vira HTTP 400.
 *  - validar: formato + regras de calendário e duração da seção 2 (dia útil,
 *    funcionamento, antecedência, duração máxima). É o que o formulário mostra.
 *
 * Regras que dependem do banco (conflito de horário, capacidade do laboratório,
 * limite de reservas do aluno) ficam no serviço.
 */
public class ReservaValidator {

    private static final LocalTime HORA_ABERTURA = LocalTime.of(7, 0);
    private static final LocalTime HORA_FECHAMENTO = LocalTime.of(23, 0);
    private static final int MAX_ANTECEDENCIA_DIAS = 30;

    public List<String> validar(Reserva reserva) {
        return validar(reserva, null);
    }

    /**
     * Valida formato e regras de calendário. Para reserva recorrente, valide a
     * PRIMEIRA ocorrência: a antecedência de 30 dias vale para ela, e as semanas
     * seguintes são só repetições.
     */
    public List<String> validar(Reserva reserva, Perfil perfil) {
        List<String> erros = validarFormato(reserva);

        if (reserva == null) {
            return erros;
        }

        LocalDate data = reserva.getData();
        if (data != null) {
            LocalDate hoje = LocalDate.now();

            if (!data.isAfter(hoje)) {
                erros.add("A data da reserva deve ser futura.");
            }

            if (data.isAfter(hoje.plusDays(MAX_ANTECEDENCIA_DIAS))) {
                erros.add("A data deve estar no máximo " + MAX_ANTECEDENCIA_DIAS + " dias à frente.");
            }

            if (data.getDayOfWeek() == DayOfWeek.SATURDAY
                    || data.getDayOfWeek() == DayOfWeek.SUNDAY) {
                erros.add("A reserva deve ocorrer de segunda a sexta-feira.");
            }
        }

        LocalTime inicio = reserva.getHoraInicio();
        LocalTime fim = reserva.getHoraFim();

        if (inicio != null && fim != null) {
            if (inicio.isBefore(HORA_ABERTURA) || fim.isAfter(HORA_FECHAMENTO)) {
                erros.add("O funcionamento é das 07:00 às 23:00.");
            }

            if (fim.isAfter(inicio)) {
                long horas = Duration.between(inicio, fim).toHours();
                long limiteHoras = (perfil == Perfil.ALUNO) ? 2L : 4L;

                if (horas > limiteHoras) {
                    erros.add("A duração máxima para o perfil é de " + limiteHoras + " horas.");
                }
            }
        }

        return erros;
    }

    /** Só o que é formato: campos presentes e bem escritos. */
    public List<String> validarFormato(Reserva reserva) {
        List<String> erros = new ArrayList<>();

        if (reserva == null) {
            erros.add("A reserva não foi informada.");
            return erros;
        }

        if (reserva.getLaboratorioId() == null) {
            erros.add("Selecione um laboratório.");
        }

        if (reserva.getData() == null) {
            erros.add("Informe a data da reserva.");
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

            if (!fim.isAfter(inicio)) {
                erros.add("O horário final deve ser posterior ao inicial.");
            }
        }

        if (reserva.getParticipantes() < 1) {
            erros.add("Informe pelo menos um participante.");
        }

        String finalidade = reserva.getFinalidade() != null ? reserva.getFinalidade().trim() : "";
        if (finalidade.length() < 5 || finalidade.length() > 200) {
            erros.add("A finalidade deve ter entre 5 e 200 caracteres.");
        }

        return erros;
    }
}
