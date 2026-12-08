package br.edu.ifsp.labreserva.dto;

/** Usuário como a API mostra: nunca inclui senha nem hash (D01). */
public class UsuarioDTO {

    private final Long id;
    private final String nome;
    private final String perfil;

    public UsuarioDTO(Long id, String nome, String perfil) {
        this.id = id;
        this.nome = nome;
        this.perfil = perfil;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getPerfil() { return perfil; }
}
