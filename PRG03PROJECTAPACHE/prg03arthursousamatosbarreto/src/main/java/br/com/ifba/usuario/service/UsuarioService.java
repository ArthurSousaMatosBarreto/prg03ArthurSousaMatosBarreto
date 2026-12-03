package br.com.ifba.usuario.service;

import br.com.ifba.infrastructure.exception.NegocioException;
import br.com.ifba.usuario.dao.UsuarioIDao;
import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.exception.UsuarioNaoEncontradoException;
import br.com.ifba.usuario.validar.ValidadorCadastro;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UsuarioService implements UsuarioIService {

    private final UsuarioIDao dao;

    @Override
    public Usuario save(Usuario usuario) {
        log.info("Salvando usuário: {}", usuario.getLogin());
        if (!ValidadorCadastro.cpfValido(usuario.getCpf())) {
            log.warn("CPF inválido no cadastro do login: {}", usuario.getLogin());
            throw new NegocioException("CPF inválido.");
        }
        boolean senhaForte = ValidadorCadastro.senhaForte(usuario.getSenha());
        log.debug("senha forte: {}", senhaForte); // só o resultado, nunca a senha
        if (!senhaForte) {
            log.warn("Senha fraca no cadastro do login: {}", usuario.getLogin());
            throw new NegocioException("Senha deve ter entre "
                    + ValidadorCadastro.TAMANHO_SENHA_MINIMO + " e "
                    + ValidadorCadastro.TAMANHO_SENHA_MAXIMO + " caracteres.");
        }
        validarLogin(usuario, null);
        Usuario salvo = dao.save(usuario);
        log.info("Usuário cadastrado: {}", salvo.getLogin());
        return salvo;
    }

    @Override
    public Usuario update(Usuario usuario) {
        log.info("Atualizando usuário id={}", usuario.getId());
        buscarOuFalhar(usuario.getId()); // lança UsuarioNaoEncontradoException se não existir
        validarLogin(usuario, usuario.getId());
        return dao.update(usuario);
    }

    @Override
    public void delete(Usuario usuario) {
        log.info("Removendo usuário id={}", usuario.getId());
        dao.delete(usuario);
    }

    @Override
    public Usuario findById(Long id) {
        return buscarOuFalhar(id);
    }

    @Override
    public List<Usuario> findAll() {
        return dao.findAll();
    }

    @Override
    public List<Usuario> findByNome(String termo) {
        return dao.findByNome(termo);
    }

    @Override
    public Usuario autenticar(String login, String senha) {
        Usuario usuario;
        try {
            usuario = dao.findByLogin(login);
            // Spring Data devolve null quando não acha; o Fake lança a exceção.
            // Os dois caminhos caem no mesmo catch.
            if (usuario == null) {
                throw new UsuarioNaoEncontradoException(login);
            }
        } catch (UsuarioNaoEncontradoException e) {
            log.warn("login inexistente: {}", login);
            // mesma mensagem da senha errada: não revela se o login existe
            throw new NegocioException("Login ou senha incorretos.");
        }
        if (!usuario.autenticar(login, senha)) {
            log.warn("senha incorreta para o login: {}", login);
            throw new NegocioException("Login ou senha incorretos.");
        }
        if (!usuario.isAtivo()) {
            log.warn("login inativo tentou entrar: {}", login);
            throw new NegocioException("Usuário inativo não pode entrar.");
        }
        log.info("Login realizado: {}", login);
        return usuario;
    }

    // login: sem palavra proibida e sem repetir (idIgnorado = o próprio usuário, na edição)
    private void validarLogin(Usuario usuario, Long idIgnorado) {
        if (ValidadorCadastro.contemPalavraProibida(usuario.getLogin())) {
            log.warn("Login com palavra proibida: {}", usuario.getLogin());
            throw new NegocioException("Login contém palavra não permitida.");
        }
        if (dao.existsByLogin(usuario.getLogin(), idIgnorado)) {
            log.warn("Login já existe: {}", usuario.getLogin());
            throw new NegocioException("Já existe um usuário com o login: " + usuario.getLogin());
        }
    }

    private Usuario buscarOuFalhar(Long id) {
        return dao.findById(id)
                .orElseThrow(() -> new UsuarioNaoEncontradoException(id));
    }
}