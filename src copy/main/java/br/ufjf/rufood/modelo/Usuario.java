/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.modelo;

import br.ufjf.rufood.excecao.DadoInvalidoException;
import br.ufjf.rufood.util.Validador;

/**
 * Superclasse abstrata de todos os perfis de usuário (Cliente, Restaurante e
 * Motoboy). Reúne o que é comum - nome, e-mail de acesso e senha - e deixa
 * para as subclasses o que muda (tipo de perfil e documento).
 *
 * Não pode ser instanciada: todo usuário real é de um dos três perfis.
 * Os setters validam os dados; assim a regra fica junto do dado
 * (encapsulamento) e nenhum objeto existe em estado inválido.
 */
public abstract class Usuario implements Identificavel {

    private int id;
    private String nome;
    private String email;
    private String senha;

    protected Usuario(String nome, String email, String senha) throws DadoInvalidoException {
        setNome(nome);
        setEmail(email);
        setSenha(senha);
    }

    /** Nome do perfil exibido na interface ("Cliente", "Restaurante", "Motoboy"). */
    public abstract String getTipo();

    /** Documento do usuário já formatado (CPF ou CNPJ, conforme o perfil). */
    public abstract String getDocumentoFormatado();

    /** Confere a senha digitada no login. */
    public boolean confereSenha(String senhaDigitada) {
        return senha.equals(senhaDigitada);
    }

    /** Iniciais do nome para o avatar da interface (ex.: "Pizzaria Bella" vira "PB"). */
    public String getIniciais() {
        String[] partes = nome.trim().split(" ");
        String iniciais = partes[0].substring(0, 1);
        if (partes.length > 1 && !partes[partes.length - 1].isEmpty()) {
            iniciais += partes[partes.length - 1].substring(0, 1);
        }
        return iniciais.toUpperCase();
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public final void setNome(String nome) throws DadoInvalidoException {
        this.nome = Validador.nome("Nome", nome);
    }

    public String getEmail() {
        return email;
    }

    public final void setEmail(String email) throws DadoInvalidoException {
        this.email = Validador.email(email);
    }

    /** Usado apenas pela persistência para gravar o arquivo. */
    public String getSenha() {
        return senha;
    }

    public final void setSenha(String senha) throws DadoInvalidoException {
        this.senha = Validador.senha(senha);
    }

    /** Dois usuários são iguais quando têm o mesmo id (contrato equals/hashCode). */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Usuario)) {
            return false;
        }
        Usuario outro = (Usuario) o;
        return id == outro.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return getTipo() + ": " + nome + " <" + email + ">";
    }
}
