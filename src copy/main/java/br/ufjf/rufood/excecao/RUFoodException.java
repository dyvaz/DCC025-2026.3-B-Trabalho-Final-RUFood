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
 * Exceção base (verificada) de todas as regras de negócio do RUFood.
 *
 * Por ser verificada, o compilador obriga quem chama a tratar o erro
 * (try-catch) ou a declará-lo (throws) - assim nenhuma regra é ignorada
 * por descuido. As exceções específicas herdam desta classe, o que permite
 * à interface gráfica tratar todas de uma vez com um único catch.
 */
public class RUFoodException extends Exception {

    public RUFoodException(String mensagem) {
        super(mensagem);
    }

    public RUFoodException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
