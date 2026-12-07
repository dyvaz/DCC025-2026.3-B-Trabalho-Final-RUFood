/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.modelo.pedido;

import br.ufjf.rufood.excecao.DadoInvalidoException;
import br.ufjf.rufood.util.Validador;
import java.math.BigDecimal;

/**
 * Linha de um pedido: qual item, por quanto e em que quantidade.
 *
 * Guarda uma "fotografia" do nome e do preço no momento da compra:
 * se o restaurante mudar o preço depois, o pedido antigo continua correto.
 */
public class ItemPedido {

    private final int idItem;
    private final String nome;
    private final BigDecimal precoUnitario;
    private int quantidade;

    public ItemPedido(int idItem, String nome, BigDecimal precoUnitario, int quantidade)
            throws DadoInvalidoException {
        this.idItem = idItem;
        this.nome = Validador.obrigatorio("Item", nome);
        this.precoUnitario = Validador.positivo("Preço", precoUnitario);
        setQuantidade(quantidade);
    }

    /** Preço unitário x quantidade. */
    public BigDecimal getSubtotal() {
        return precoUnitario.multiply(new BigDecimal(quantidade));
    }

    public int getIdItem() {
        return idItem;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public int getQuantidade() {
        return quantidade;
    }

    /** Quantidade sempre positiva. */
    public final void setQuantidade(int quantidade) throws DadoInvalidoException {
        this.quantidade = Validador.positivo("Quantidade", quantidade);
    }

    @Override
    public String toString() {
        return quantidade + "x " + nome;
    }
}
