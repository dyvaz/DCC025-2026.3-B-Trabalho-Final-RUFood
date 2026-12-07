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
 * Lançada quando e-mail ou senha não conferem no login.
 * A mensagem é genérica de propósito: não revela se o e-mail existe.
 */
public class AutenticacaoException extends RUFoodException {

    public AutenticacaoException() {
        super("E-mail ou senha incorretos.");
    }
}
