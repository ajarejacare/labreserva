package br.edu.ifsp.labreserva.dto;

import java.util.ArrayList;
import java.util.List;

import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.UsuarioSessao;
import br.edu.ifsp.labreserva.service.DadosInvalidosException;

/**
 * Único ponto de conversão entre entidades e DTOs (D04).
 *
 * Commands e JSPs não convertem nada: os Commands chamam este montador (ou o
 * serviço, que também usa o montador), e as JSPs só recebem DTOs prontos.
 *
 * Regra de ouro: um campo que não existe no DTO não pode vazar na API. É por isso
 * que não há conversão de Usuario (entidade com senhaHash) para DTO: só existe a
 * conversão de UsuarioSessao, que nem tem senha.
 */
public final class Montador {

    private Montador() {
    }

    // ---------- Saída: entidade -> DTO ----------

    public static UsuarioDTO paraDTO(UsuarioSessao usuario) {
        return new UsuarioDTO(usuario.getId(), usuario.getNome(), usuario.getPerfil().name());
    }

    public static LaboratorioDTO paraDTO(Laboratorio lab) {
        return new LaboratorioDTO(lab.getId(), lab.getCodigo(), lab.getNome(),
                lab.getCapacidade(), lab.getRecursos(), lab.isAtivo());
    }

    public static List<LaboratorioDTO> paraDTOsLaboratorio(List<Laboratorio> laboratorios) {
        List<LaboratorioDTO> dtos = new ArrayList<>();
        for (Laboratorio lab : laboratorios) {
            dtos.add(paraDTO(lab));
        }
        return dtos;
    }

    /**
     * Converte uma reserva. O serviço informa os dados que a entidade não tem
     * (código do laboratório, nome do dono) e se o usuário pode cancelar.
     * Passe nomeUsuario/ocultarDetalhes para esconder dados de terceiros.
     */
    public static ReservaDTO paraDTO(Reserva r, String laboratorioCodigo,
            String usuarioNome, boolean ocultarDetalhes, boolean podeCancelar) {
        return new ReservaDTO(
                r.getId(),
                r.getLaboratorioId(),
                laboratorioCodigo,
                r.getUsuarioId(),
                ocultarDetalhes ? null : usuarioNome,
                r.getData(),
                r.getHoraInicio(),
                r.getHoraFim(),
                r.getParticipantes(),
                ocultarDetalhes ? null : r.getFinalidade(),
                r.getStatus().name(),
                r.getCriadaEm(),
                r.getGrupoRecorrencia(),
                podeCancelar);
    }

    /** Só data e horas: é o que a API pública pode mostrar. */
    public static FaixaOcupadaDTO paraFaixa(Reserva r) {
        return new FaixaOcupadaDTO(r.getData(), r.getHoraInicio(), r.getHoraFim());
    }

    // ---------- Entrada: DTO -> entidade ----------

    public static Laboratorio paraEntidade(LaboratorioEntradaDTO dto) {
        exigirCorpo(dto);

        Laboratorio lab = new Laboratorio();
        lab.setCodigo(dto.getCodigo());
        lab.setNome(dto.getNome());
        // Campo ausente vira 0 e o validador reclama ("capacidade deve ser maior que zero").
        lab.setCapacidade(dto.getCapacidade() == null ? 0 : dto.getCapacidade());
        lab.setRecursos(dto.getRecursos());
        // Se o cliente não informou "ativo", o laboratório nasce ativo.
        lab.setAtivo(dto.getAtivo() == null || dto.getAtivo());
        return lab;
    }

    public static Reserva paraEntidade(ReservaEntradaDTO dto) {
        exigirCorpo(dto);

        Reserva r = new Reserva();
        r.setLaboratorioId(dto.getLaboratorioId());
        r.setData(dto.getData());
        r.setHoraInicio(dto.getHoraInicio());
        r.setHoraFim(dto.getHoraFim());
        // Campo ausente vira 0 e o validador reclama ("informe pelo menos um participante").
        r.setParticipantes(dto.getParticipantes() == null ? 0 : dto.getParticipantes());
        r.setFinalidade(dto.getFinalidade());
        return r;
    }

    private static void exigirCorpo(Object dto) {
        if (dto == null) {
            throw new DadosInvalidosException("Corpo da requisição ausente.");
        }
    }
}
