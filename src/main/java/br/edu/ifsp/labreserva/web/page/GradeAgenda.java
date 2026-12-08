package br.edu.ifsp.labreserva.web.page;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import br.edu.ifsp.labreserva.dto.ReservaDTO;

/**
 * Modelo de visão da agenda: uma tabela "horas x dias" já pronta para a JSP.
 * Montar a grade é trabalho de apresentação (do Page Controller); a JSP só desenha.
 */
public class GradeAgenda {

    public static final int PRIMEIRA_HORA = 7;
    public static final int ULTIMA_HORA = 22; // última faixa: 22h-23h

    /** Cabeçalho de uma coluna (um dia útil). */
    public static class Dia {
        private final String rotulo;

        Dia(String rotulo) {
            this.rotulo = rotulo;
        }

        public String getRotulo() { return rotulo; }
    }

    /** Uma célula da grade: LIVRE, PENDENTE, CONFIRMADA ou PASSADO. */
    public static class Celula {
        private final String situacao;
        private final String linkReservar;

        Celula(String situacao, String linkReservar) {
            this.situacao = situacao;
            this.linkReservar = linkReservar;
        }

        public String getSituacao() { return situacao; }
        /** Endereço para reservar esta faixa (só nas livres); vazio nas demais. */
        public String getLinkReservar() { return linkReservar; }
    }

    /** Uma linha da grade: uma hora e suas 5 células. */
    public static class Linha {
        private final String hora;
        private final List<Celula> celulas = new ArrayList<>();

        Linha(String hora) {
            this.hora = hora;
        }

        public String getHora() { return hora; }
        public List<Celula> getCelulas() { return celulas; }
    }

    private final List<Dia> dias = new ArrayList<>();
    private final List<Linha> linhas = new ArrayList<>();

    public List<Dia> getDias() { return dias; }
    public List<Linha> getLinhas() { return linhas; }

    /**
     * @param segunda    segunda-feira da semana mostrada
     * @param reservas   reservas ativas da semana
     * @param urlReserva início do endereço de reserva (já com o contexto), ex.: "/app/reservas/nova"
     */
    public static GradeAgenda montar(LocalDate segunda, List<ReservaDTO> reservas,
            Long laboratorioId, String urlReserva) {

        GradeAgenda grade = new GradeAgenda();
        DateTimeFormatter formatoDia = DateTimeFormatter.ofPattern("dd/MM");
        String[] nomes = {"Seg", "Ter", "Qua", "Qui", "Sex"};
        LocalDate hoje = LocalDate.now();

        for (int i = 0; i < 5; i++) {
            grade.dias.add(new Dia(nomes[i] + " " + segunda.plusDays(i).format(formatoDia)));
        }

        for (int hora = PRIMEIRA_HORA; hora <= ULTIMA_HORA; hora++) {
            LocalTime inicio = LocalTime.of(hora, 0);
            Linha linha = new Linha(String.format("%02d:00", hora));

            for (int i = 0; i < 5; i++) {
                LocalDate data = segunda.plusDays(i);
                String situacao = procurarSituacao(reservas, data, inicio);

                if (situacao == null) {
                    if (data.isAfter(hoje)) {
                        String link = urlReserva + "?laboratorioId=" + laboratorioId
                                + "&data=" + data
                                + "&horaInicio=" + inicio
                                + "&horaFim=" + inicio.plusHours(1);
                        linha.celulas.add(new Celula("LIVRE", link));
                    } else {
                        linha.celulas.add(new Celula("PASSADO", ""));
                    }
                } else {
                    linha.celulas.add(new Celula(situacao, ""));
                }
            }
            grade.linhas.add(linha);
        }

        return grade;
    }

    /** Devolve o status da reserva que cobre aquela hora naquele dia, ou null se estiver livre. */
    private static String procurarSituacao(List<ReservaDTO> reservas, LocalDate data, LocalTime hora) {
        for (ReservaDTO r : reservas) {
            boolean mesmoDia = r.getData().equals(data);
            boolean cobreHora = !hora.isBefore(r.getHoraInicio()) && hora.isBefore(r.getHoraFim());

            if (mesmoDia && cobreHora) {
                return r.getStatus();
            }
        }
        return null;
    }

    /** Segunda-feira da semana de uma data. */
    public static LocalDate segundaDaSemana(LocalDate data) {
        return data.minusDays(data.getDayOfWeek().getValue() - DayOfWeek.MONDAY.getValue());
    }
}
