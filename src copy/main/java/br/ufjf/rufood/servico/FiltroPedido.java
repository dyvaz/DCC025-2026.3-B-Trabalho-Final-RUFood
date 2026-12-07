/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.servico;

import br.ufjf.rufood.modelo.pedido.Pedido;

/**
 * Critério de seleção de pedidos (interface de um único método).
 * Por ter um só método, pode ser implementada com uma expressão lambda:
 *   filtrarPedidos(p -> p.getIdCliente() == cliente.getId())
 */
public interface FiltroPedido {

    boolean aceita(Pedido pedido);
}
