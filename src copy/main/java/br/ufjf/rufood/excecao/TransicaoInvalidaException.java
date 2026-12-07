/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.excecao;

/**
 * Lançada quando se tenta mudar a situação de um pedido de forma inválida,
 * por exemplo encerrar a entrega de um pedido que ainda está em preparo.
 */
public class TransicaoInvalidaException extends RUFoodException {

    public TransicaoInvalidaException(String situacaoAtual, String acao) {
        super("Não é possível " + acao + ": o pedido está \"" + situacaoAtual + "\".");
    }
}
