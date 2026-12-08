package br.csi.avaliadordeprojetos.model.usuario;

public record DadosUsuario(Long id, String login, String permissao) {

    public DadosUsuario(Usuario usuario){
        this(usuario.getId(), usuario.getLogin(), usuario.getPermissao());
    }
}