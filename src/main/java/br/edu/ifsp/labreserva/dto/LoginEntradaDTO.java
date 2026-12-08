package br.edu.ifsp.labreserva.dto;

/** Corpo de POST /api/auth/login. */
public class LoginEntradaDTO {

    private String email;
    private String senha;

    public String getEmail() { return email; }
    public String getSenha() { return senha; }
}
