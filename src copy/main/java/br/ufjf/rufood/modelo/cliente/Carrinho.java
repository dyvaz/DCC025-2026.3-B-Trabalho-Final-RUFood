/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.modelo.cliente;

import br.ufjf.rufood.excecao.DadoInvalidoException;
import br.ufjf.rufood.excecao.OperacaoInvalidaException;
import br.ufjf.rufood.modelo.pedido.ItemPedido;
import br.ufjf.rufood.modelo.restaurante.ItemCardapio;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Carrinho em que o Cliente monta o pedido antes de confirmar.
 * Contém itens de um único restaurante. Não é gravado em arquivo:
 * vive só enquanto o cliente está usando o sistema.
 */
public class Carrinho {

    private int idRestaurante;
    private final List<ItemPedido> itens = new ArrayList<>();

    /**
     * Adiciona um item do cardápio. Se ele já estiver no carrinho, soma a
     * quantidade. Itens indisponíveis não podem ser adicionados.
     */
    public void adicionar(ItemCardapio item, int quantidade)
            throws DadoInvalidoException, OperacaoInvalidaException {
        if (!item.isDisponivel()) {
            throw new OperacaoInvalidaException("\"" + item.getNome() + "\" não está disponível no momento.");
        }
        if (!estaVazio() && idRestaurante != item.getIdRestaurante()) {
            throw new OperacaoInvalidaException("O carrinho só pode ter itens de um restaurante por vez.");
        }
        idRestaurante = item.getIdRestaurante();
        ItemPedido existente = buscar(item.getId());
        if (existente != null) {
            existente.setQuantidade(existente.getQuantidade() + quantidade);
        } else {
            itens.add(new ItemPedido(item.getId(), item.getNome(), item.getPreco(), quantidade));
        }
    }

    /** Altera a quantidade de um item; zero ou menos remove o item. */
    public void alterarQuantidade(int idItem, int quantidade) throws DadoInvalidoException {
        ItemPedido item = buscar(idItem);
        if (item == null) {
            return;
        }
        if (quantidade <= 0) {
            itens.remove(item);
        } else {
            item.setQuantidade(quantidade);
        }
    }

    public void remover(int idItem) {
        ItemPedido item = buscar(idItem);
        if (item != null) {
            itens.remove(item);
        }
    }

    public ItemPedido buscar(int idItem) {
        for (ItemPedido item : itens) {
            if (item.getIdItem() == idItem) {
                return item;
            }
        }
        return null;
    }

    /** Quantidade de um item no carrinho (0 se não estiver). */
    public int quantidadeDe(int idItem) {
        ItemPedido item = buscar(idItem);
        return item == null ? 0 : item.getQuantidade();
    }

    /** Soma dos valores dos itens (sem desconto e sem frete). */
    public BigDecimal getSubtotal() {
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        for (ItemPedido item : itens) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    /** Volume = quantidade total de itens (regra da especificação). */
    public int getVolume() {
        int volume = 0;
        for (ItemPedido item : itens) {
            volume += item.getQuantidade();
        }
        return volume;
    }

    public boolean estaVazio() {
        return itens.isEmpty();
    }

    public void limpar() {
        itens.clear();
        idRestaurante = 0;
    }

    public int getIdRestaurante() {
        return idRestaurante;
    }

    /** Devolve uma cópia: quem está de fora não altera a lista interna. */
    public List<ItemPedido> getItens() {
        return new ArrayList<>(itens);
    }
}
