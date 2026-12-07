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
 * Lançada quando há falha ao ler ou gravar os arquivos de dados.
 * Encapsula a IOException original (causa) para não perder o detalhe.
 */
public class PersistenciaException extends RUFoodException {

    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

    public PersistenciaException(String mensagem) {
        super(mensagem);
    }
}
