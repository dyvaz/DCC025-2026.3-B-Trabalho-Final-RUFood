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
 * Lançada quando o cupom informado não existe no restaurante do pedido
 * ou já passou da data de validade.
 */
public class CupomInvalidoException extends RUFoodException {

    public CupomInvalidoException(String mensagem) {
        super(mensagem);
    }
}
