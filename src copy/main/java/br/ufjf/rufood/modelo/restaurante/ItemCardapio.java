/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.modelo.restaurante;

import br.ufjf.rufood.excecao.DadoInvalidoException;
import br.ufjf.rufood.modelo.Identificavel;
import br.ufjf.rufood.util.Validador;
import java.math.BigDecimal;

/**
 * Item vendido no cardápio de um restaurante.
 * Pode pertencer a uma seção (combos, entradas, sobremesas...), estar
 * disponível ou não para compra e ser marcado como prato do dia.
 */
public class ItemCardapio implements Identificavel {

    /** Seção usada quando o restaurante não informa nenhuma. */
    public static final String SECAO_PADRAO = "Principais";

    private int id;
    private int idRestaurante;
    private String nome;
    private String descricao;
    private BigDecimal preco;
    private String secao;
    private boolean disponivel;
    private boolean pratoDoDia;

    public ItemCardapio(String nome, String descricao, BigDecimal preco, String secao,
            boolean disponivel, boolean pratoDoDia) throws DadoInvalidoException {
        setNome(nome);
        setDescricao(descricao);
        setPreco(preco);
        setSecao(secao);
        this.disponivel = disponivel;
        this.pratoDoDia = pratoDoDia;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public int getIdRestaurante() {
        return idRestaurante;
    }

    /** Definido pelo Restaurante quando o item entra no cardápio. */
    void setIdRestaurante(int idRestaurante) {
        this.idRestaurante = idRestaurante;
    }

    public String getNome() {
        return nome;
    }

    public final void setNome(String nome) throws DadoInvalidoException {
        this.nome = Validador.nome("Nome do item", nome);
    }

    public String getDescricao() {
        return descricao;
    }

    public final void setDescricao(String descricao) throws DadoInvalidoException {
        this.descricao = Validador.obrigatorio("Descrição", descricao);
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public final void setPreco(BigDecimal preco) throws DadoInvalidoException {
        this.preco = Validador.positivo("Preço", preco);
    }

    public String getSecao() {
        return secao;
    }

    /** Seção vazia vira a seção padrão. */
    public final void setSecao(String secao) {
        this.secao = (secao == null || secao.trim().isEmpty()) ? SECAO_PADRAO : secao.trim();
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }

    public boolean isPratoDoDia() {
        return pratoDoDia;
    }

    public void setPratoDoDia(boolean pratoDoDia) {
        this.pratoDoDia = pratoDoDia;
    }

    @Override
    public String toString() {
        return nome + " (" + secao + ")";
    }
}
