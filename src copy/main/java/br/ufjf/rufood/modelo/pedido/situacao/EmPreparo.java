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

/**
 * O restaurante aceitou e está preparando. Neste estado o pedido aparece
 * para os motoboys; quando um deles retira, o pedido sai para entrega.
 */
public class EmPreparo extends SituacaoPedido {

    public static final String NOME = "Em preparo";

    @Override
    public String getNome() {
        return NOME;
    }

    @Override
    public int getEtapa() {
        return 1;
    }

    @Override
    public SituacaoPedido sairParaEntrega() {
        return new EmEntrega();
    }
}
