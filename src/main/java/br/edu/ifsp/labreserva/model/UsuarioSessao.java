package br.edu.ifsp.labreserva.model;

import java.io.Serializable;

import br.edu.ifsp.labreserva.model.enums.Perfil;

/**
 * Único objeto guardado na sessão HTTP (S03): só id, nome e perfil.
 * Não existe campo de senha aqui de propósito.
 *
 * Também é o "usuário autenticado" que os serviços recebem como parâmetro (L03).
 */
public class UsuarioSessao implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String nome;
    private final Perfil perfil;

    public UsuarioSessao(Long id, String nome, Perfil perfil) {
        this.id = id;
        this.nome = nome;
        this.perfil = perfil;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public Perfil getPerfil() { return perfil; }

    public boolean isAdmin() { return perfil == Perfil.ADMIN; }
}
