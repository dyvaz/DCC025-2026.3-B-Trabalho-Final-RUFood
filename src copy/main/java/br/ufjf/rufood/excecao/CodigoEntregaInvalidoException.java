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
 * Lançada quando o Motoboy informa um código de entrega diferente do
 * código gerado para o Cliente. Nesse caso a entrega não é encerrada.
 */
public class CodigoEntregaInvalidoException extends RUFoodException {

    public CodigoEntregaInvalidoException() {
        super("Código de entrega incorreto. Confirme o código com o cliente.");
    }
}
