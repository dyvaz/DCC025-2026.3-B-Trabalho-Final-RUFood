/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.modelo.pedido.situacao;

/** Situação final: o cliente recebeu o pedido. Nenhuma transição é permitida. */
public class Entregue extends SituacaoPedido {

    public static final String NOME = "Entregue";

    @Override
    public String getNome() {
        return NOME;
    }

    @Override
    public int getEtapa() {
        return 3;
    }

    @Override
    public boolean estaEmAndamento() {
        return false;
    }
}
