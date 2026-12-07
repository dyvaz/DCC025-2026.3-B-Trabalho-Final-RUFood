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
 * Lançada quando uma operação viola uma regra de negócio que não é de
 * validação de campo nem de situação do pedido. Exemplos: restaurante
 * fechado ou lotado, pedido já assumido por outro motoboy, remover conta
 * com pedidos em andamento.
 */
public class OperacaoInvalidaException extends RUFoodException {

    public OperacaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
