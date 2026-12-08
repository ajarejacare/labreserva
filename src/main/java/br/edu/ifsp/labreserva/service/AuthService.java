package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.model.UsuarioSessao;

/**
 * Contrato de autenticação (S01). Usado pelo login da web, pela API e pelo
 * importador de linha de comando.
 */
public interface AuthService {

    /**
     * Confere e-mail e senha.
     *
     * @return os dados que ficam na sessão (id, nome e perfil - nunca a senha)
     * @throws CredenciaisInvalidasException se o e-mail não existe OU a senha está errada;
     *         a mensagem é a mesma nos dois casos para não revelar quais e-mails existem
     */
    UsuarioSessao autenticar(String email, String senha);

    /**
     * Busca um usuário pelo e-mail. Só o administrador pode usar; serve para o
     * importador criar reservas em nome do dono de cada linha do CSV.
     *
     * @throws AcessoNegadoException se quem pede não é ADMIN
     * @throws NaoEncontradoException se não existe usuário com esse e-mail
     */
    UsuarioSessao obterPorEmail(UsuarioSessao administrador, String email);
}
